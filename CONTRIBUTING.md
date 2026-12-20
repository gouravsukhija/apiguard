# Contributing

Start with a small synthetic example and the expected compatibility decision. For security concerns use the [private reporting process](SECURITY.md).

1. Branch from `main`. Keep the proposed change focused.
2. Use JDK 21, Maven 3.9, Node.js 24 and npm. Run `mvn -B -ntp -f backend/pom.xml verify` from the root.
3. In `frontend` run `npm ci --ignore-scripts`, `npm run lint`, `npm run build` and `node scripts/test-report.mjs` after building the JAR.
4. For packaging changes, follow the [container checks](docs/integration.md). Update both npm lockfiles when shared report dependencies change.
5. Open a pull request describing the behavior, regression tests, compatibility implications and limits. Redact input data, local paths and logs.

Test a changed contract and an unchanged or compatible control. For shared schemas cover request-only, response-only and combined usage. Keep analysis deterministic. Document changes in [the changelog](CHANGELOG.md).

Contribute only material you have the right to share under [Apache 2.0](LICENSE). Respect the [code of conduct](CODE_OF_CONDUCT.md).
