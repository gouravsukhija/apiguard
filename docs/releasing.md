# Release checklist

Use semantic versions for published artifacts. Keep unreleased changes under **Unreleased**. This repository has no automatic publication workflow.

1. Choose the release version and align the Maven project, frontend package, lockfile, JAR references, tests and examples. Record user-visible changes, compatibility policy changes and migration steps.
2. Require **Verify APIGuard** to pass on the exact candidate. Inspect tests, registry advisories, Gitleaks, image scan and the CycloneDX inventory. Resolve or explicitly review remaining risks.
3. Run **API Change Analysis** on both sample pairs. Confirm PASS on the first and an uploaded report followed by FAIL on the e-commerce pair. Check the report on desktop and mobile.
4. Verify ownership of source, examples and imagery. Review [third-party obligations](../THIRD_PARTY.md), preserve notices and prepare required source or license materials for the exact distribution. Confirm a private vulnerability reporting route.
5. Confirm the intended public contents, Actions logs and artifact exposure with the owner before any visibility change.
6. With explicit release approval, tag the verified commit as `vMAJOR.MINOR.PATCH`. Publish only approved artifacts with checksums, the matching inventory and release notes. For images, record immutable digests and tested platforms.
7. Verify installation from a clean environment. Keep prior versions available and document any withdrawn version.
