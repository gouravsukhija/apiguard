# APIGuard
APIGuard compares OpenAPI contracts using deterministic compatibility and governance checks.

## Compatibility policy

PASS means the supported checks found no blocking change. It does not certify all
OpenAPI semantics or establish which consumers call an endpoint at runtime.

| Change on an existing operation | Decision |
| --- | --- |
| Remove a path, method, declared response status or parameter | Block |
| Add a required parameter, make one mandatory or require the request body | Block |
| Add an optional parameter or relax parameter requiredness | Allow |
| Change a parameter type or remove a value from an existing parameter enum | Block |
| Add a mandatory request field or make an optional request field mandatory | Block |
| Make a required request field optional | Allow |
| Make a required response field optional | Block |
| Add a response field or make an optional response field mandatory | Allow |
| Remove a component, field or nested property, change a field or array item type, or remove a schema enum value | Block |
| Add an operation or response status, or report documentation issues alone | Allow |

Each row assumes no other changes. Operation parameters override path parameters
with the same location and name. A shared schema blocks if either usage breaks.
The engine counts a schema change once and evaluates each endpoint usage separately.
It uses prior references for removed components and request rules for components
without a recognized usage. Component removals block even when unused. These are
conservative policy choices and may require review.

Breaking changes produce HIGH overall risk and a failed gate. A high-risk endpoint
also blocks independently. Summary, description and parameter documentation
findings are advisory. Exit code 2 indicates an execution or input error.

Scope is OpenAPI 3.0 with directly declared parameters and named component schemas.
External references are not resolved. Authentication, inline body comparisons,
constraints, content negotiation, enum widening and OpenAPI 3.1 semantics need
separate review. Parsing is not full specification validation.

## CLI Usage

APIGuard can be run as a CLI tool, making it suitable for direct use in CI/CD pipelines.

### Command syntax

```
java -jar apiguard.jar analyze --old <path> --new <path> \
  [--output summary|markdown|json] \
  [--save-markdown <file>] \
  [--save-json <file>]
```

**Required:**
- `--old` — path to the old OpenAPI spec file
- `--new` — path to the new OpenAPI spec file

**Optional:**
- `--output` — output format printed to stdout (default: `summary`)
  - `summary` — compact terminal-friendly summary
  - `markdown` — full markdown analysis report
  - `json` — full `CiCdAnalysisResultDto` as JSON
- `--save-markdown <file>` — write markdown summary to the specified file
- `--save-json <file>` — write full JSON result to the specified file

### Output modes

**summary** (default):
```
APIGuard Analysis Summary
Pipeline Decision: FAIL
Reasons:
* Breaking changes detected
* Overall API risk classified as HIGH
* One or more endpoints are classified as HIGH risk
Overall Risk: HIGH
Breaking Changes: 1
Governance Issues: 2
Impacted Endpoints: 1
High-Risk Endpoints: 1
Suggested Actions: 7
```

**markdown** — prints the `markdownSummary` from the CI/CD analysis result.

**json** — prints the full `CiCdAnalysisResultDto` with `analyzeResponse`, `analysisSummary`, `pipelineDecision`, and `markdownSummary`.

### Exit codes

| Code | Meaning |
|------|---------|
| `0`  | PASS — no breaking changes or high-risk issues |
| `1`  | FAIL — breaking changes or high-risk issues detected |
| `2`  | Error — invalid arguments or file loading failure |

### Example

```bash
java -jar apiguard.jar analyze --old specs/v1.yaml --new specs/v2.yaml --output summary
echo "Exit: $?"
```

---

## Docker Usage

Build the image:

```bash
docker build -t apiguard:latest .
```

Run analysis with mounted spec files:

```bash
docker run --rm \
  -v $(pwd)/specs:/specs \
  apiguard:latest \
  analyze --old /specs/old.yaml --new /specs/new.yaml --output summary
```

Save output files:

```bash
docker run --rm \
  -v $(pwd)/specs:/specs \
  -v $(pwd)/reports:/reports \
  apiguard:latest \
  analyze --old /specs/old.yaml --new /specs/new.yaml \
  --output markdown \
  --save-markdown /reports/analysis.md \
  --save-json /reports/analysis.json
```

Use the exit code in a CI script:

```bash
docker run --rm -v $(pwd)/specs:/specs apiguard:latest \
  analyze --old /specs/old.yaml --new /specs/new.yaml
if [ $? -ne 0 ]; then
  echo "APIGuard: breaking changes or high-risk issues detected"
  exit 1
fi
```

---

## HTTP API

When launched without the `analyze` command, APIGuard starts as a normal Spring Boot web application:

```bash
java -jar apiguard.jar
```

Endpoints:
- `POST /api/v1/analyze-change` — full analysis response
- `POST /api/v1/ci-analyze` — CI/CD analysis with pipeline decision and markdown summary
