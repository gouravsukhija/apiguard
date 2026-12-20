# Third-party software

The Apache License 2.0 covers APIGuard's original code. Dependencies and images retain their own licenses. Preserve their notices when redistributing them.

| Scope | Components | Where to review |
| --- | --- | --- |
| Java | Spring Boot, Swagger Parser v3, Jackson, SnakeYAML, embedded Tomcat | Maven POMs and the nested JARs in BOOT-INF/lib |
| HTML generator | React, React DOM, Tailwind CSS, PostCSS, Autoprefixer, tsx | backend/report-runtime/package-lock.json and installed license files |
| Web demo | Next.js, Monaco, Lucide and platform-specific packages | frontend/package-lock.json and installed license files |
| Container | Eclipse Temurin, Alpine and Node.js | Image SBOM and upstream distributions |

The web demo's dependency tree includes platform-specific libvips packages with LGPL declarations. The report image uses a separate lockfile and does not install the Next.js demo. Review notices for included data packages such as caniuse-lite (CC BY 4.0), the selected runtime and all target architectures before redistributing binaries. No third-party source is relicensed here.

The verification workflow generates a CycloneDX image inventory. Inspect the actual artifact, preserve applicable license and NOTICE files, and review obligations for modified or redistributed components. An inventory alone does not establish license clearance.
