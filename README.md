# APIGuard

**API Change Intelligence for OpenAPI 3.0**

APIGuard compares two API contracts, flags breaking changes and traces shared schemas to potentially affected operations. A deterministic policy explains why a change passes or blocks deployment. The CLI, Markdown summary and standalone HTML report use the same analysis.

[Compatibility policy](backend/README.md) ? [Docker and CI](docs/integration.md) ? [Architecture](docs/architecture.md) ? [Contributing](CONTRIBUTING.md) ? [Security](SECURITY.md)

## Try a passing comparison

Use JDK 21 and Maven 3.9. Run these commands from a terminal with Git installed.

~~~sh
git clone https://github.com/gouravsukhija/apiguard.git
cd apiguard
mvn -B -ntp -f backend/pom.xml package
java -jar backend/target/apiguard-0.0.1-SNAPSHOT.jar analyze --old backend/specs/pass-old.yaml --new backend/specs/pass-new.yaml --output summary
~~~

Expect `Pipeline Decision: PASS` and exit code 0. Java alone runs the analysis once the JAR is built. The [Docker example](docs/integration.md#docker) works without a local JDK.

## Investigate a blocked change

Use the bundled e-commerce contracts. Create a fresh output directory for each run. The CLI refuses to overwrite saved files.

~~~sh
mkdir apiguard-output
java -jar backend/target/apiguard-0.0.1-SNAPSHOT.jar analyze --old specs/ecommerce-v1.yaml --new specs/ecommerce-v1.1.yaml --output summary --save-json apiguard-output/result.json
~~~

**Exit 1 is expected here.** The candidate removes a method and enum values and changes schema fields. The reference run reported 7 breaking changes, 9 governance findings and 11 potentially affected endpoints. Of these, 10 were high risk. Review the changed operations and the 25 suggested actions before deciding how to migrate clients.

To create an interactive HTML file, use Node.js 24 and npm.

~~~sh
cd frontend
npm ci --ignore-scripts
npm run report -- --json ../apiguard-output/result.json --output ../apiguard-output/report.html
cd ..
~~~

Open `apiguard-output/report.html` locally. The report shows the gate reasons, breaking changes, endpoint dependencies, governance findings and suggested fixes. Raw source is excluded unless you supply both `--old` and `--new` to the report command. Adding them embeds both entire specifications.

## What the decision means

| Exit | Meaning | Next step |
| --- | --- | --- |
| 0 | Supported checks passed | Review unsupported contract changes separately. |
| 1 | Compatibility policy blocked the change | Read the decision reasons and review affected endpoints. |
| 2 | Input, analysis or file handling failed | Fix the error and rerun before making a release decision. |

An optional request field becoming required can break callers. A required response field becoming optional can break readers. APIGuard checks each usage of a shared schema. Endpoint impact comes from contract references. Only runtime evidence can establish which clients actually use an operation.

## Scope and limits

- Use self-contained OpenAPI 3.0.x YAML or JSON with `info.title`, `info.version` and `paths`. Each file is limited to 2 MiB. External references, multiple YAML documents, aliases, anchors, explicit YAML tags and duplicate keys are rejected.
- Three built-in governance checks flag missing operation summaries, operation descriptions and operation parameter descriptions. They are advisory and fixed in code.
- Review security requirements, constraints, inline body changes, media types, response enum expansion, unresolved references and composition semantics manually. Parsing does not replace a full OpenAPI validator. Swagger 2 and OpenAPI 3.1 are outside this release.
- This is a source preview. No public registry image or downloadable binary is required. Build from a reviewed revision.

## Guides

- [CLI, HTTP API and troubleshooting](backend/README.md)
- [Docker, GitHub Actions and consumer repositories](docs/integration.md)
- [Validation and release process](docs/releasing.md)
- [Change history](CHANGELOG.md) and [community expectations](CODE_OF_CONDUCT.md)

## License

Original APIGuard code is available under [Apache License 2.0](LICENSE). See [third-party software](THIRD_PARTY.md) for dependency and redistribution notes.
