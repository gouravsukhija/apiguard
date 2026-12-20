'use client';

import { useState } from 'react';
import type { GovernanceIssue } from '@/types/api';
import { methodBadgeClass } from '@/lib/methodBadge';
import { useStaticReport } from '@/lib/staticReportContext';

interface Props {
  governanceIssues: GovernanceIssue[];
}

const RULE_LABELS: Record<string, string> = {
  MISSING_OPERATION_DESCRIPTION: 'Missing Operation Descriptions',
  MISSING_OPERATION_SUMMARY:     'Missing Operation Summaries',
  MISSING_PARAMETER_DESCRIPTION: 'Missing Parameter Descriptions',
  MISSING_RESPONSE_DESCRIPTION:  'Missing Response Documentation',
  UNDOCUMENTED_ERROR:            'Undocumented Error Responses',
};

// label · dot · badge colors per rule
const RULE_COLORS: Record<string, {
  label: string;
  dot: string;
  badge: string;
}> = {
  MISSING_OPERATION_DESCRIPTION: {
    label: 'text-amber-700 dark:text-amber-400',
    dot:   'bg-amber-400 dark:bg-amber-500',
    badge: 'bg-amber-100 dark:bg-amber-900/60 text-amber-700 dark:text-amber-400',
  },
  MISSING_OPERATION_SUMMARY: {
    label: 'text-yellow-700 dark:text-yellow-400',
    dot:   'bg-yellow-400 dark:bg-yellow-500',
    badge: 'bg-yellow-100 dark:bg-yellow-900/60 text-yellow-700 dark:text-yellow-400',
  },
  MISSING_PARAMETER_DESCRIPTION: {
    label: 'text-blue-700 dark:text-blue-400',
    dot:   'bg-blue-400 dark:bg-blue-500',
    badge: 'bg-blue-100 dark:bg-blue-900/60 text-blue-700 dark:text-blue-400',
  },
  MISSING_RESPONSE_DESCRIPTION: {
    label: 'text-violet-700 dark:text-violet-400',
    dot:   'bg-violet-400 dark:bg-violet-500',
    badge: 'bg-violet-100 dark:bg-violet-900/60 text-violet-700 dark:text-violet-400',
  },
  UNDOCUMENTED_ERROR: {
    label: 'text-red-700 dark:text-red-400',
    dot:   'bg-red-400 dark:bg-red-500',
    badge: 'bg-red-100 dark:bg-red-900/60 text-red-700 dark:text-red-400',
  },
};

const DEFAULT_RULE_COLORS = {
  label: 'text-gray-700 dark:text-gray-200',
  dot:   'bg-gray-400 dark:bg-gray-500',
  badge: 'bg-gray-100 dark:bg-gray-800 text-gray-600 dark:text-gray-400',
};

const SEVERITY_CLS: Record<string, string> = {
  HIGH:   'bg-red-50 dark:bg-red-950/50 text-red-700 dark:text-red-400 border-red-200 dark:border-red-900',
  MEDIUM: 'bg-amber-50 dark:bg-amber-950/50 text-amber-700 dark:text-amber-400 border-amber-200 dark:border-amber-900',
  LOW:    'bg-blue-50 dark:bg-blue-950/50 text-blue-700 dark:text-blue-400 border-blue-200 dark:border-blue-900',
};

interface RuleGroup {
  ruleId: string;
  label: string;
  issues: GovernanceIssue[];
}

function buildGroups(issues: GovernanceIssue[]): RuleGroup[] {
  const map = new Map<string, RuleGroup>();
  for (const gi of issues) {
    if (!map.has(gi.ruleId)) {
      map.set(gi.ruleId, {
        ruleId: gi.ruleId,
        label: RULE_LABELS[gi.ruleId] ?? gi.ruleId,
        issues: [],
      });
    }
    map.get(gi.ruleId)!.issues.push(gi);
  }
  return [...map.values()];
}

function IssueRow({ gi }: { gi: GovernanceIssue }) {
  return (
    <li className="px-4 py-2.5 flex flex-wrap items-start gap-x-3 gap-y-1">
      {gi.method && (
        <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-bold border flex-shrink-0 ${methodBadgeClass(gi.method)}`}>
          {gi.method.toUpperCase()}
        </span>
      )}
      {gi.path && (
        <span className="text-xs font-mono text-gray-700 dark:text-gray-300 flex-shrink-0">{gi.path}</span>
      )}
      {gi.severity && (
        <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-semibold border flex-shrink-0 ${SEVERITY_CLS[gi.severity] ?? 'bg-gray-100 dark:bg-gray-800 text-gray-500 dark:text-gray-400 border-gray-200 dark:border-gray-700'}`}>
          {gi.severity}
        </span>
      )}
      {gi.message && (
        <span className="text-xs text-gray-500 dark:text-gray-400 leading-relaxed w-full">{gi.message}</span>
      )}
    </li>
  );
}

function RuleGroupRow({ group }: { group: RuleGroup }) {
  const [open, setOpen] = useState(true);
  const colors = RULE_COLORS[group.ruleId] ?? DEFAULT_RULE_COLORS;

  return (
    <div className="border-b border-gray-100 dark:border-gray-800 last:border-0">
      <button
        type="button"
        onClick={() => setOpen((v) => !v)}
        aria-expanded={open}
        className="w-full flex items-center gap-2.5 px-4 py-2.5 bg-gray-50/70 dark:bg-gray-800/30 hover:bg-gray-100/70 dark:hover:bg-gray-800/60 transition-colors text-left"
      >
        <span className={`w-2 h-2 rounded-full flex-shrink-0 ${colors.dot}`} aria-hidden="true" />
        <span className={`flex-1 text-xs font-semibold ${colors.label}`}>
          {group.label}
        </span>
        <span className={`inline-flex items-center justify-center min-w-[1.25rem] h-5 px-1.5 rounded text-xs font-bold ${colors.badge}`}>
          {group.issues.length}
        </span>
        <svg
          className={`w-3.5 h-3.5 text-gray-400 dark:text-gray-500 transition-transform flex-shrink-0 ${open ? 'rotate-180' : ''}`}
          viewBox="0 0 14 14"
          fill="none"
          aria-hidden="true"
        >
          <path d="M3 5l4 4 4-4" stroke="currentColor" strokeWidth="1.25" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </button>
      <div hidden={!open}>
        <ul className="divide-y divide-gray-100 dark:divide-gray-800">
          {group.issues.map((gi, i) => <IssueRow key={i} gi={gi} />)}
        </ul>
      </div>
    </div>
  );
}

export default function GovernanceIssuesPanel({ governanceIssues }: Props) {
  const isStatic = useStaticReport();
  const [open, setOpen] = useState(isStatic);
  const groups = buildGroups(governanceIssues);

  return (
    <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
      <button
        type="button"
        onClick={() => setOpen((v) => !v)}
        className="w-full bg-gray-50 dark:bg-gray-800/50 border-b border-gray-200 dark:border-gray-800 px-4 py-3 flex items-center justify-between hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
        aria-expanded={open}
      >
        <div className="flex items-center gap-3">
          <h3 className="text-sm font-semibold text-gray-900 dark:text-white">Governance &amp; Compliance</h3>
          <span className="text-xs font-semibold text-gray-500 dark:text-gray-400 bg-gray-100 dark:bg-gray-700 border border-gray-200 dark:border-gray-600 px-2 py-0.5 rounded">
            {governanceIssues.length}
          </span>
          {groups.length > 0 && (
            <span className="text-xs text-gray-400 dark:text-gray-500">
              · {groups.length} rule{groups.length !== 1 ? 's' : ''}
            </span>
          )}
        </div>
        <svg
          className={`w-4 h-4 text-gray-400 dark:text-gray-500 transition-transform flex-shrink-0 ${open ? 'rotate-180' : ''}`}
          viewBox="0 0 16 16"
          fill="none"
          aria-hidden="true"
        >
          <path d="M4 6l4 4 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </button>

      <div hidden={!open}>
        {governanceIssues.length === 0 ? (
          <div className="px-6 py-10 flex flex-col items-center gap-2 text-center">
            <svg className="w-6 h-6 text-gray-300 dark:text-gray-600" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path d="M9 12.5l2 2 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
              <path d="M12 2l2.4 4.9L20 8l-4 3.9.9 5.6L12 15l-4.9 2.5.9-5.6L4 8l5.6-1.1L12 2Z" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round" />
            </svg>
            <p className="text-sm text-gray-400 dark:text-gray-500">No governance issues detected.</p>
          </div>
        ) : (
          <div>
            {groups.map((g) => <RuleGroupRow key={g.ruleId} group={g} />)}
          </div>
        )}
      </div>
    </div>
  );
}
