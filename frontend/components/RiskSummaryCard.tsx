import type { RiskSummary } from '@/types/api';

interface Props {
  riskSummary: RiskSummary;
  endpointImpactCount?: number;
}

function Metric({ label, value }: { label: string; value: string | number }) {
  return (
    <div className="text-center">
      <p className="text-2xl font-bold text-gray-900 dark:text-white">{value}</p>
      <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">{label}</p>
    </div>
  );
}

export default function RiskSummaryCard({ riskSummary, endpointImpactCount }: Props) {
  const isHigh = riskSummary.riskLevel === 'HIGH';

  return (
    <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
      <div
        className={`px-6 py-4 border-b flex items-center justify-between ${
          isHigh
            ? 'bg-red-50 dark:bg-red-950/40 border-red-100 dark:border-red-900'
            : 'bg-green-50 dark:bg-green-950/40 border-green-100 dark:border-green-900'
        }`}
      >
        <h3 className="text-sm font-semibold text-gray-900 dark:text-white">Risk Summary</h3>
        <span
          className={`inline-flex items-center px-2.5 py-0.5 rounded text-xs font-bold border ${
            isHigh
              ? 'bg-red-100 dark:bg-red-900 text-red-700 dark:text-red-300 border-red-200 dark:border-red-800'
              : 'bg-green-100 dark:bg-green-900 text-green-700 dark:text-green-300 border-green-200 dark:border-green-800'
          }`}
        >
          {riskSummary.riskLevel}
        </span>
      </div>
      <div className={`px-6 py-6 grid gap-6 ${endpointImpactCount !== undefined ? 'grid-cols-2 sm:grid-cols-4' : 'grid-cols-2 sm:grid-cols-3'}`}>
        <Metric label="Breaking Changes" value={riskSummary.breakingChangeCount} />
        <Metric label="Governance Issues" value={riskSummary.governanceIssueCount} />
        {endpointImpactCount !== undefined && (
          <Metric label="Affected Endpoints" value={endpointImpactCount} />
        )}
        <Metric label="Has Breaking Changes" value={riskSummary.hasBreakingChanges ? 'Yes' : 'No'} />
      </div>
    </div>
  );
}
