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

## CLI

Build from the repository root using `mvn -B -ntp -f backend/pom.xml package` with Java 21.

~~~sh
java -jar backend/target/apiguard-0.0.1-SNAPSHOT.jar analyze --old backend/specs/pass-old.yaml --new backend/specs/pass-new.yaml --output summary
~~~

Use `--output summary` (default), `--output markdown` or `--output json`. Use `--save-json FILE` and `--save-markdown FILE` independently of the console format. Output files must be new and their parent directories must exist. The exit codes are 0 for PASS, 1 for FAIL and 2 for input, execution or output errors.

## Local HTTP API

Run the same JAR without arguments to listen on 127.0.0.1 port 8080. Requests are JSON objects with string fields `oldSpec` and `newSpec` containing the full documents. This example uses curl and jq from the repository root with the server running.

~~~sh
jq -n --rawfile oldSpec backend/specs/pass-old.yaml --rawfile newSpec backend/specs/pass-new.yaml '{oldSpec:$oldSpec,newSpec:$newSpec}' | curl -fsS -H 'Content-Type: application/json' --data-binary @- http://127.0.0.1:8080/api/v1/ci-analyze
~~~

- `POST /api/v1/analyze-change` returns contract changes, schema and endpoint impact, governance, risk and recommendations.
- `POST /api/v1/ci-analyze` adds the analysis summary, pipeline decision and Markdown. A successful HTTP response can contain a failed policy decision.

To run the optional demo, start the backend, then run `npm ci --ignore-scripts` and `npm run dev -- --hostname 127.0.0.1` in `frontend`. Open http://127.0.0.1:3000/demo. The demo stores inputs in session storage for the source viewer.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| Java release 21 unsupported | Run `mvn -version` and point JAVA_HOME to JDK 21. |
| CLI exits with 2 | Check input paths, encoding, required metadata, input limits and unused output filenames. |
| HTTP 400 or 413 | Check the JSON envelope, 6 MiB request limit and 2 MiB limit per contract. |
| Report rejects the input | Use a fresh full CI JSON result from this version. Provide both source paths or neither. |
| Docker cannot write output | Bind a fresh directory writable by the runtime UID. See the [Docker guide](../docs/integration.md). |
| Demo reports backend unavailable | Start the JAR without `analyze` and confirm the local server is on port 8080. |
