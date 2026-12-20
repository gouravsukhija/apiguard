'use client';

import type { AnalyzeResponse, BreakingChange, GovernanceIssue } from '@/types/api';

const BREAKING_META: Record<string, { label: string; severity: 'critical' | 'high' }> = {
  ENDPOINT_REMOVED:              { label: 'Endpoint Removed',              severity: 'critical' },
  PARAMETER_ADDED:               { label: 'Required Parameter Added',      severity: 'high' },
  FIELD_ADDED:                   { label: 'Required Field Added',          severity: 'high' },
  OBJECT_PROPERTY_ADDED:         { label: 'Required Nested Field Added',   severity: 'high' },
  OBJECT_PROPERTY_REMOVED:       { label: 'Nested Field Removed',          severity: 'high' },
  ARRAY_ITEM_TYPE_CHANGED:       { label: 'Array Item Type Changed',       severity: 'high' },
  SCHEMA_REMOVED:                { label: 'Schema Removed',                severity: 'high' },
  FIELD_REMOVED:                 { label: 'Field Removed',                 severity: 'high' },
  FIELD_REQUIRED_CHANGED:        { label: 'Field Requiredness Changed',          severity: 'high' },
  FIELD_TYPE_CHANGED:            { label: 'Field Type Changed',            severity: 'high' },
  ENUM_VALUE_REMOVED:            { label: 'Enum Value Removed',            severity: 'high' },
  PARAMETER_REMOVED:             { label: 'Parameter Removed',             severity: 'high' },
  PARAMETER_REQUIRED_CHANGED:    { label: 'Parameter Became Required',     severity: 'high' },
  PARAMETER_TYPE_CHANGED:        { label: 'Parameter Type Changed',        severity: 'high' },
  RESPONSE_REMOVED:              { label: 'Response Status Removed',       severity: 'high' },
  REQUEST_BODY_REQUIRED_CHANGED: { label: 'Request Body Became Required',  severity: 'high' },
};

const GOV_LABELS: Record<string, string> = {
  MISSING_OPERATION_DESCRIPTION: 'Missing Operation Descriptions',
  MISSING_OPERATION_SUMMARY:     'Missing Operation Summaries',
  MISSING_PARAMETER_DESCRIPTION: 'Missing Parameter Descriptions',
  MISSING_RESPONSE_DESCRIPTION:  'Missing Response Documentation',
  UNDOCUMENTED_ERROR:            'Undocumented Error Responses',
};

interface BreakingGroup {
  type: string;
  label: string;
  severity: 'critical' | 'high';
  entries: Array<{ method: string | null; path: string | null; description: string | null }>;
}

interface GovGroup {
  ruleId: string;
  label: string;
  entries: Array<{ method: string | null; path: string | null; message: string | null }>;
}

function groupBreaking(changes: BreakingChange[]): BreakingGroup[] {
  const map = new Map<string, BreakingGroup>();
  for (const bc of changes) {
    if (!map.has(bc.type)) {
      const meta = BREAKING_META[bc.type] ?? { label: bc.type, severity: 'high' as const };
      map.set(bc.type, { type: bc.type, ...meta, entries: [] });
    }
    map.get(bc.type)!.entries.push({ method: bc.method, path: bc.path, description: bc.description });
  }
  return [...map.values()].sort((a, b) =>
    a.severity === b.severity ? 0 : a.severity === 'critical' ? -1 : 1
  );
}

function groupGovernance(issues: GovernanceIssue[]): GovGroup[] {
  const map = new Map<string, GovGroup>();
  for (const gi of issues) {
    if (!map.has(gi.ruleId)) {
      map.set(gi.ruleId, { ruleId: gi.ruleId, label: GOV_LABELS[gi.ruleId] ?? gi.ruleId, entries: [] });
    }
    map.get(gi.ruleId)!.entries.push({ method: gi.method, path: gi.path, message: gi.message });
  }
  return [...map.values()];
}

function deriveImpacts(result: AnalyzeResponse): string[] {
  const out: string[] = [];

  if (result.riskSummary?.hasBreakingChanges) out.push('Deployment blocked — breaking changes detected');

  const affected = result.endpointImpacts?.length ?? 0;
  if (affected > 0) out.push(`${affected} affected endpoint${affected > 1 ? 's' : ''}`);

  const removed = (result.breakingChanges ?? []).filter(bc => bc.type === 'ENDPOINT_REMOVED').length;
  if (removed > 0) out.push(`${removed} endpoint${removed > 1 ? 's' : ''} permanently removed`);

  const schemas = new Set((result.schemaDiffs ?? []).map(d => d.schemaName).filter(Boolean));
  if (schemas.size > 0) out.push(`${schemas.size} schema model${schemas.size > 1 ? 's' : ''} modified`);

  const govCount = result.riskSummary?.governanceIssueCount ?? 0;
  if (govCount > 0) out.push(`${govCount} governance violation${govCount > 1 ? 's' : ''} detected`);

  return out;
}

function ColHeader({
  title,
  count,
  accent = 'default',
}: {
  title: string;
  count?: number;
  accent?: 'red' | 'amber' | 'blue' | 'default';
}) {
  const titleCls =
    accent === 'red'   ? 'text-red-600 dark:text-red-400'
    : accent === 'amber' ? 'text-amber-600 dark:text-amber-400'
    : accent === 'blue'  ? 'text-blue-600 dark:text-blue-400'
    : 'text-gray-500 dark:text-gray-400';

  const badgeCls =
    accent === 'red'   ? 'bg-red-100 dark:bg-red-900/60 text-red-700 dark:text-red-400'
    : accent === 'amber' ? 'bg-amber-100 dark:bg-amber-900/60 text-amber-700 dark:text-amber-400'
    : accent === 'blue'  ? 'bg-blue-100 dark:bg-blue-900/60 text-blue-700 dark:text-blue-400'
    : 'bg-gray-100 dark:bg-gray-800 text-gray-500 dark:text-gray-400';

  return (
    <div className="flex items-center gap-1.5 mb-2.5 pb-2 border-b border-gray-100 dark:border-gray-800">
      <span className={`text-[10px] font-bold uppercase tracking-wider ${titleCls}`}>{title}</span>
      {count !== undefined && (
        <span className={`inline-flex items-center justify-center min-w-[1.1rem] h-[1.1rem] px-1 rounded-full text-[10px] font-bold ${badgeCls}`}>
          {count}
        </span>
      )}
    </div>
  );
}

export default function ComparisonSummary({ result }: { result: AnalyzeResponse }) {
  const breakingGroups = groupBreaking(result.breakingChanges ?? []);
  const govGroups = groupGovernance(result.governanceIssues ?? []);
  const impacts = deriveImpacts(result);

  return (
    <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
      <div className="px-4 py-3 border-b border-gray-100 dark:border-gray-800 flex items-center gap-2">
        <h3 className="text-sm font-semibold text-gray-900 dark:text-white">Comparison Summary</h3>
        <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-[10px] font-bold border ${
          result.riskSummary?.hasBreakingChanges
            ? 'bg-red-50 dark:bg-red-950/50 text-red-700 dark:text-red-400 border-red-200 dark:border-red-900'
            : 'bg-emerald-50 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-400 border-emerald-200 dark:border-emerald-900'
        }`}>
          {result.riskSummary?.riskLevel ?? 'UNKNOWN'} RISK
        </span>
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-3 divide-x divide-gray-100 dark:divide-gray-800">

        {/* Breaking Changes */}
        <div className="px-4 py-3">
          <ColHeader title="Breaking Changes" count={result.breakingChanges?.length ?? 0} accent="red" />
          {breakingGroups.length === 0 ? (
            <p className="text-[11px] text-gray-400 dark:text-gray-500 italic">None detected</p>
          ) : (
            breakingGroups.map((g) => (
              <div key={g.type} className="mb-2.5 last:mb-0">
                <div className="flex items-center gap-1 mb-1">
                  <span className={`w-1.5 h-1.5 rounded-full flex-shrink-0 ${
                    g.severity === 'critical' ? 'bg-red-500' : 'bg-orange-400'
                  }`} />
                  <span className={`text-[11px] font-semibold leading-tight ${
                    g.severity === 'critical' ? 'text-red-600 dark:text-red-400' : 'text-orange-600 dark:text-orange-400'
                  }`}>
                    {g.label}
                    {g.entries.length > 1 && (
                      <span className="font-normal text-gray-400 dark:text-gray-600 ml-1">({g.entries.length})</span>
                    )}
                  </span>
                </div>
                <ul className="pl-3 space-y-0.5">
                  {g.entries.map((e, i) => (
                    <li key={i} className="text-[11px] font-mono text-gray-600 dark:text-gray-400 leading-snug truncate">
                      {e.method && e.method !== '*' ? `${e.method} ` : ''}{e.path ?? e.description ?? '—'}
                    </li>
                  ))}
                </ul>
              </div>
            ))
          )}
        </div>

        {/* Governance Issues */}
        <div className="px-4 py-3">
          <ColHeader title="Governance Issues" count={result.governanceIssues?.length ?? 0} accent="amber" />
          {govGroups.length === 0 ? (
            <p className="text-[11px] text-gray-400 dark:text-gray-500 italic">None detected</p>
          ) : (
            govGroups.map((g) => (
              <div key={g.ruleId} className="mb-2.5 last:mb-0">
                <p className="text-[11px] font-semibold text-amber-600 dark:text-amber-400 mb-1 leading-tight">
                  {g.label}
                  <span className="font-normal text-gray-400 dark:text-gray-600 ml-1">({g.entries.length})</span>
                </p>
                <ul className="pl-1 space-y-0.5">
                  {g.entries.slice(0, 3).map((e, i) => (
                    <li key={i} className="flex items-start gap-1 text-[11px] font-mono text-gray-600 dark:text-gray-400 leading-snug">
                      <span className="text-gray-300 dark:text-gray-600 flex-shrink-0 select-none">·</span>
                      <span className="truncate">
                        {e.method ? `${e.method} ` : ''}{e.path ?? e.message ?? '—'}
                      </span>
                    </li>
                  ))}
                  {g.entries.length > 3 && (
                    <li className="text-[11px] text-gray-400 dark:text-gray-600 italic pl-2.5">
                      +{g.entries.length - 3} more
                    </li>
                  )}
                </ul>
              </div>
            ))
          )}
        </div>

        {/* Impact */}
        <div className="px-4 py-3">
          <ColHeader title="Impact" accent="blue" />
          {impacts.length === 0 ? (
            <p className="text-[11px] text-gray-400 dark:text-gray-500 italic">No significant impact</p>
          ) : (
            <ul className="space-y-1.5">
              {impacts.map((item) => (
                <li key={item} className="flex items-start gap-1.5">
                  <span className="w-1.5 h-1.5 rounded-full bg-blue-400 dark:bg-blue-500 flex-shrink-0 mt-1" />
                  <span className="text-[11px] text-gray-600 dark:text-gray-400 leading-snug">{item}</span>
                </li>
              ))}
            </ul>
          )}
        </div>

      </div>
    </div>
  );
}
