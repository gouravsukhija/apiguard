# APIGuard

APIGuard compares OpenAPI contracts, identifies breaking changes, traces potentially affected endpoints and reports governance findings. Its deterministic checks produce a deployment decision for CI.

## Run the examples

From the repository root with JDK 21 and Maven installed, build the application and run the passing sample.

~~~sh
mvn -f backend/pom.xml package
java -jar backend/target/apiguard-0.0.1-SNAPSHOT.jar analyze --old backend/specs/pass-old.yaml --new backend/specs/pass-new.yaml --output summary
~~~

To see a blocked deployment, run the e-commerce comparison.

~~~sh
java -jar backend/target/apiguard-0.0.1-SNAPSHOT.jar analyze --old specs/ecommerce-v1.yaml --new specs/ecommerce-v1.1.yaml --output summary
~~~

Exit code 0 means the supported checks passed. Exit code 1 means the policy blocked the change. Exit code 2 means analysis could not complete.

## Generate an HTML report

In GitHub Actions, select **API Change Analysis** and **Run workflow**. The default e-commerce comparison intentionally fails the quality gate after uploading the report. Download the report artifact and open its HTML file locally.

See the [compatibility policy](backend/README.md#compatibility-policy) for coverage and limitations. Endpoint impact is inferred from contract references. Review changes outside the supported checks before deploying.
