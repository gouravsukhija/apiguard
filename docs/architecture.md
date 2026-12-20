# Architecture

The Java application starts the CLI when its first argument is `analyze`. Otherwise it serves the local REST API. The CLI and `/api/v1/ci-analyze` call the same CI analysis service.

1. `SpecReader` checks size, YAML structure and reference locality before invoking Swagger Parser with resolution disabled. The engine reuses the two parsed OpenAPI models.
2. `SemanticDiffService` compares paths, operations, parameters, required request bodies and removed response statuses. `SchemaDiffServiceImpl` compares component properties, arrays, requiredness and enum changes.
3. `RequestResponseAnalysisServiceImpl` builds reverse dependency edges and follows references with a visited set. It uses previous usages for removed components. References in composed schemas inform impact without proving composition equivalence.
4. `BreakingChangeService` evaluates changes by usage. `EndpointImpactSummaryServiceImpl` groups findings by operation. `GovernanceService` checks documentation on the candidate contract.
5. `RiskClassificationService` and `PipelineDecisionServiceImpl` calculate risk and gate reasons. `AISuggestionService` uses deterministic rules without a model or external analysis provider.
6. The CLI renders summary, Markdown or JSON. The Next.js demo forwards requests to the local backend. The standalone generator consumes the CI response and renders React markup and embedded styles.

Keep compatibility decisions in Java. Add each change type to regression tests, report labels and recommendation checks. Avoid deriving policy from presentation text. Keep external resolution disabled and carry structured metadata through every layer.
