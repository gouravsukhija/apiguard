import type { InvestigationResult } from '@/types/report';
import { enrichImpacts } from '@/lib/enrichImpacts';
import SuggestionsPanel from './SuggestionsPanel';
import DeploymentBanner from './DeploymentBanner';
import EndpointImpactPanel from './EndpointImpactPanel';
import SchemaChangesPanel from './SchemaChangesPanel';
import GovernanceIssuesPanel from './GovernanceIssuesPanel';
import ComparisonSummary from './ComparisonSummary';
import SourceDiffPanel from './SourceDiffPanel';

interface Props {
  result: InvestigationResult;
}

/**
 * Self-contained Investigation Report.
 *
 * Receives a single InvestigationResult and renders the complete report.
 * Has no dependencies on routing, localStorage, application state, or
 * backend calls — making it renderable in any React host:
 *
 *   Web app (Next.js)  →  import and pass result from handleAnalyze
 *   CI/CD static HTML  →  renderToStaticMarkup(<InvestigationReport result={json} />)
 *   VS Code WebView    →  Vite bundle, inject window.__APIGUARD_RESULT__
 *   Future dashboard   →  any React renderer
 */
export default function InvestigationReport({ result }: Props) {
  const { analysis, artifacts } = result;
  const enrichedImpacts = enrichImpacts(analysis);
  const hasSourceDiff = !!(artifacts?.oldSpec && artifacts?.newSpec);

  return (
    <div className="flex flex-col gap-3">
      {/* 1. Can I deploy? */}
      <DeploymentBanner result={analysis} decision={result.pipelineDecision} />

      {/* 2. Which endpoints are affected? */}
      <EndpointImpactPanel endpointImpacts={enrichedImpacts} />

      {/* 3. What schema changes caused this? */}
      <SchemaChangesPanel
        schemaDiffs={analysis.schemaDiffs ?? []}
        schemaImpacts={analysis.schemaImpacts ?? []}
      />

      {/* 4. Which governance rules failed? */}
      <GovernanceIssuesPanel governanceIssues={analysis.governanceIssues ?? []} />

      {/* 5. Overall summary */}
      <ComparisonSummary result={analysis} />
      <SuggestionsPanel suggestions={analysis.suggestions} />

      {/* 6. Raw specification diff — only when specs are available in artifacts */}
      {hasSourceDiff && (
        <SourceDiffPanel oldSpec={artifacts!.oldSpec!} newSpec={artifacts!.newSpec!} />
      )}
    </div>
  );
}
