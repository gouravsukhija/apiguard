import type { AnalyzeResponse } from './api';

/**
 * Provenance for a generated report.
 * Identifies when and where the report was produced.
 */
export interface ReportMetadata {
  /** ISO 8601 timestamp — when the report was generated */
  generatedAt: string;
  /** Which host produced the report: 'apiguard-web' | 'apiguard-ci' | 'apiguard-cli' */
  generatedBy: string;
  /** Report schema version — increment if the InvestigationResult shape changes */
  reportVersion: string;
}

/**
 * Files and content assets attached to a report.
 * Both specs are optional — a report loaded from a stored JSON file may not
 * carry the raw specs, and the SourceDiffPanel simply does not render.
 *
 * Future additions: htmlReport, jsonReport, patchFile, ...
 */
export interface ReportArtifacts {
  /** Raw YAML/JSON of the baseline specification */
  oldSpec?: string;
  /** Raw YAML/JSON of the candidate specification */
  newSpec?: string;
}

/**
 * Self-contained model for a complete Investigation Report.
 *
 * Uses composition rather than inheritance so that future capabilities
 * (git metadata, PR context, pipeline data, runtime logs, AI insights,
 * MCP assessment) can be added as sibling namespaces without polluting
 * the analysis fields or requiring a redesign:
 *
 *   result.metadata   — provenance
 *   result.analysis   — semantic diff (today)
 *   result.artifacts  — attached files (today)
 *   result.runtime    — (future)
 *   result.ai         — (future)
 *   result.mcp        — (future)
 *
 * The InvestigationReport React component receives this as its single prop
 * and is renderable in any React host without modification.
 */
export interface InvestigationResult {
  metadata: ReportMetadata;
  analysis: AnalyzeResponse;
  pipelineDecision?: { status: 'PASS' | 'FAIL'; reasons: string[] };
  artifacts?: ReportArtifacts;
}
