# Contributing to APIGuard

## Branches and reviews

- Start from current `main`. Use a fork if you have no write access. Use a focused branch such as `fix/required-query`, `feat/response-headers` or `docs/docker-setup`.
- Open a pull request targeting `main` for every change, including documentation and dependency updates. Never push directly, force-push or delete `main`.
- Keep one purpose per PR. Describe the problem, expected behavior, limitations and tests. Link an issue when available. Discuss policy changes with a minimal synthetic contract before implementing them.
- Update your branch with the latest `main`, address review comments and resolve conversations. Both `source` and `container` in **Verify APIGuard** must pass on the final revision.
- A maintainer reviews outside contributions and squash-merges approved changes. The sole maintainer may merge their own PR after checks pass. See [enforcement and local safeguards](docs/branch-protection.md).

## Tests and implementation

Use JDK 21, Maven 3.9, Node.js 24 and npm. From the repository root run:

~~~sh
mvn -B -ntp -f backend/pom.xml verify
cd frontend
npm ci --ignore-scripts
npm run lint
npm run build
node scripts/test-report.mjs
~~~

- Reproduce bugs with a failing test before fixing them. Include a compatible control. For shared schemas, check request-only, response-only and combined usage.
- Keep analysis deterministic and offline. Base recommendations and report labels on the engine's findings. Do not weaken tests or suppress security checks to get a green build.
- For packaging changes follow the [container checks](docs/integration.md). Update affected lockfiles, including the report runtime when shared dependencies change. Explain new dependencies and review their licenses.
- Update relevant documentation and record user-visible changes in the [changelog](CHANGELOG.md).

## Privacy and conduct

Use synthetic inputs. Exclude credentials, private contracts, local settings, generated reports and build products. Redact logs and screenshots. Follow [SECURITY.md](SECURITY.md) for vulnerabilities. Keep sensitive details out of public issues and PRs.

Contribute only material you have the right to share under [Apache 2.0](LICENSE). Respect the [code of conduct](CODE_OF_CONDUCT.md).
