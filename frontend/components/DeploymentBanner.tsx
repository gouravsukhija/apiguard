import type { AnalyzeResponse } from '@/types/api';

interface KpiCardProps {
  value: number;
  label: string;
  accent?: 'red' | 'amber' | 'blue' | 'default';
}

function KpiCard({ value, label, accent = 'default' }: KpiCardProps) {
  const hasValue = value > 0;

  const valueClass =
    hasValue && accent === 'red'   ? 'text-red-700 dark:text-red-400'
    : hasValue && accent === 'amber' ? 'text-amber-600 dark:text-amber-400'
    : hasValue && accent === 'blue'  ? 'text-blue-600 dark:text-blue-400'
    : 'text-gray-700 dark:text-gray-300';

  const cardClass =
    hasValue && accent === 'red'
      ? 'border-red-200 dark:border-red-900/60 bg-red-50/50 dark:bg-red-950/10 hover:bg-red-50 dark:hover:bg-red-950/20'
      : hasValue && accent === 'amber'
      ? 'border-amber-200 dark:border-amber-900/60 bg-amber-50/50 dark:bg-amber-950/10 hover:bg-amber-50 dark:hover:bg-amber-950/20'
      : hasValue && accent === 'blue'
      ? 'border-blue-200 dark:border-blue-900/60 bg-blue-50/50 dark:bg-blue-950/10 hover:bg-blue-50 dark:hover:bg-blue-950/20'
      : 'border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 hover:bg-gray-50 dark:hover:bg-gray-800';

  return (
    <div className={`rounded-lg border px-4 py-2.5 flex flex-col gap-0.5 transition-colors cursor-default min-w-[80px] ${cardClass}`}>
      <p className={`text-xl font-bold tabular-nums leading-none ${valueClass}`}>{value}</p>
      <p className="text-xs text-gray-500 dark:text-gray-400 whitespace-nowrap">{label}</p>
    </div>
  );
}

interface Props {
  result: AnalyzeResponse;
  decision?: { status: 'PASS' | 'FAIL'; reasons: string[] };
}

export default function DeploymentBanner({ result, decision }: Props) {
  const isBlocked = decision ? decision.status === 'FAIL' :
    result.riskSummary.hasBreakingChanges || result.riskSummary.riskLevel === 'HIGH' ||
    result.endpointImpacts.some((ep) => ep.riskLevel === 'HIGH');
  const epCount = result.endpointImpacts?.length ?? 0;

  return (
    <div className={`rounded-xl border overflow-hidden ${
      isBlocked
        ? 'border-red-200 dark:border-red-900'
        : 'border-green-200 dark:border-green-900'
    }`}>
      <div className={`flex flex-col sm:flex-row sm:items-center gap-4 px-5 py-4 ${
        isBlocked
          ? 'bg-red-50 dark:bg-red-950/30'
          : 'bg-green-50 dark:bg-green-950/30'
      }`}>
        {/* Verdict */}
        <div className="flex items-center gap-3 flex-1 min-w-0">
          <div className={`w-9 h-9 rounded-lg flex items-center justify-center flex-shrink-0 ${
            isBlocked
              ? 'bg-red-100 dark:bg-red-900/50'
              : 'bg-green-100 dark:bg-green-900/50'
          }`}>
            {isBlocked ? (
              <svg className="w-4.5 h-4.5 text-red-600 dark:text-red-400" viewBox="0 0 20 20" fill="none" aria-hidden="true">
                <path d="M10 2.5L17.5 17H2.5L10 2.5Z" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round" />
                <path d="M10 8.5v3" stroke="currentColor" strokeWidth="1.75" strokeLinecap="round" />
                <circle cx="10" cy="13.5" r="0.75" fill="currentColor" />
              </svg>
            ) : (
              <svg className="w-4.5 h-4.5 text-green-600 dark:text-green-400" viewBox="0 0 20 20" fill="none" aria-hidden="true">
                <circle cx="10" cy="10" r="7.5" stroke="currentColor" strokeWidth="1.5" />
                <path d="M6.5 10l2.5 2.5 4.5-4.5" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            )}
          </div>
          <div className="min-w-0">
            <p className={`text-sm font-bold ${
              isBlocked ? 'text-red-800 dark:text-red-200' : 'text-green-800 dark:text-green-200'
            }`}>
              {isBlocked ? 'Deployment Blocked' : 'No blocking changes detected'}
            </p>
            <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5 leading-snug">
              {decision?.reasons.length ? decision.reasons.join(' ? ') : isBlocked
                ? 'Review the blocking findings before deployment.'
                : 'The supported contract checks passed. Review changes outside their scope.'}
            </p>
          </div>
        </div>

        {/* KPI cards */}
        <div className="flex items-center gap-2 flex-wrap sm:flex-nowrap border-t sm:border-t-0 sm:border-l border-gray-200 dark:border-gray-700/50 pt-3 sm:pt-0 sm:pl-5 flex-shrink-0">
          <KpiCard value={result.riskSummary.breakingChangeCount} label="Breaking" accent="red" />
          <KpiCard value={result.riskSummary.governanceIssueCount} label="Governance" accent="amber" />
          <KpiCard value={epCount} label="Endpoints" accent="blue" />
          <KpiCard value={result.suggestions.length} label="Suggestions" />
        </div>
      </div>
    </div>
  );
}
