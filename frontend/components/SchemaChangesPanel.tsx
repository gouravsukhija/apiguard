'use client';

import { useState } from 'react';
import type { SchemaDiff, SchemaImpact } from '@/types/api';
import { methodBadgeClass } from '@/lib/methodBadge';
import { changeTypeClass } from '@/lib/changeTypeClass';
import { useStaticReport } from '@/lib/staticReportContext';

interface Props {
  schemaDiffs: SchemaDiff[];
  schemaImpacts: SchemaImpact[];
}

type Tab = 'fields' | 'impact';

function TypeArrow({ oldType, newType }: { oldType: string | null; newType: string | null }) {
  if (!oldType && !newType) return null;
  if (oldType && newType && oldType !== newType) {
    return (
      <span className="inline-flex items-center gap-1 font-mono text-xs">
        <span className="text-gray-400 dark:text-gray-500 line-through">{oldType}</span>
        <span className="text-gray-400 dark:text-gray-500">→</span>
        <span className="text-gray-800 dark:text-gray-200">{newType}</span>
      </span>
    );
  }
  return <span className="font-mono text-xs text-gray-500 dark:text-gray-400">{newType ?? oldType}</span>;
}

function FieldChangesTab({ diffs }: { diffs: SchemaDiff[] }) {
  if (diffs.length === 0) {
    return (
      <div className="px-6 py-8 flex flex-col items-center gap-2 text-center">
        <p className="text-sm text-gray-400 dark:text-gray-500">No schema field changes detected.</p>
      </div>
    );
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-xs min-w-[520px]">
        <thead>
          <tr className="bg-gray-50 dark:bg-gray-800/60 border-b border-gray-200 dark:border-gray-700">
            <th className="text-left px-4 py-2.5 font-semibold text-gray-500 dark:text-gray-400">Schema</th>
            <th className="text-left px-4 py-2.5 font-semibold text-gray-500 dark:text-gray-400">Field</th>
            <th className="text-left px-4 py-2.5 font-semibold text-gray-500 dark:text-gray-400">Change</th>
            <th className="text-left px-4 py-2.5 font-semibold text-gray-500 dark:text-gray-400">Type</th>
            <th className="text-left px-4 py-2.5 font-semibold text-gray-500 dark:text-gray-400">Description</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-100 dark:divide-gray-700/60">
          {diffs.map((d, i) => {
            const leafField = d.propertyPath?.split('.').pop() ?? d.propertyPath ?? '—';
            return (
              <tr key={i} className="bg-white dark:bg-gray-900 hover:bg-gray-50 dark:hover:bg-gray-800/40 transition-colors">
                <td className="px-4 py-2.5 font-mono text-gray-700 dark:text-gray-300 whitespace-nowrap">{d.schemaName}</td>
                <td className="px-4 py-2.5 font-mono text-gray-500 dark:text-gray-400 whitespace-nowrap">{leafField}</td>
                <td className="px-4 py-2.5 whitespace-nowrap">
                  <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-semibold border ${changeTypeClass(d.changeType)}`}>
                    {d.changeType}
                  </span>
                </td>
                <td className="px-4 py-2.5 whitespace-nowrap">
                  <TypeArrow oldType={d.oldType} newType={d.newType} />
                </td>
                <td className="px-4 py-2.5 text-gray-500 dark:text-gray-400">{d.description ?? '—'}</td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

function OperationImpactTab({ impacts }: { impacts: SchemaImpact[] }) {
  const [expandedKeys, setExpandedKeys] = useState<Set<string>>(new Set());

  const toggle = (key: string) =>
    setExpandedKeys((prev) => {
      const next = new Set(prev);
      if (next.has(key)) next.delete(key);
      else next.add(key);
      return next;
    });

  if (impacts.length === 0) {
    return (
      <div className="px-6 py-8 flex flex-col items-center gap-2 text-center">
        <p className="text-sm text-gray-400 dark:text-gray-500">No operation impact data available.</p>
      </div>
    );
  }

  return (
    <ul className="divide-y divide-gray-100 dark:divide-gray-800">
      {impacts.map((impact, i) => {
        const key = `${impact.schemaName}:${impact.propertyPath}:${impact.changeType}:${i}`;
        const isOpen = expandedKeys.has(key);
        const leafField = impact.propertyPath?.split('.').pop() ?? impact.propertyPath ?? '—';
        const opCount = impact.impactedOperations?.length ?? 0;

        return (
          <li key={key}>
            <button
              type="button"
              onClick={() => toggle(key)}
              className="w-full flex items-center gap-3 px-6 py-3 text-left hover:bg-gray-50 dark:hover:bg-gray-800/50 transition-colors"
              aria-expanded={isOpen}
            >
              <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-semibold border flex-shrink-0 ${changeTypeClass(impact.changeType)}`}>
                {impact.changeType}
              </span>
              <span className="font-mono text-xs text-gray-700 dark:text-gray-300 flex-shrink-0">{impact.schemaName}</span>
              <span className="text-gray-400 dark:text-gray-500 text-xs flex-shrink-0">·</span>
              <span className="font-mono text-xs text-gray-500 dark:text-gray-400 flex-1 truncate">{leafField}</span>
              <span className="text-xs text-gray-400 dark:text-gray-500 flex-shrink-0 ml-auto mr-2">
                affects {opCount} operation{opCount !== 1 ? 's' : ''}
              </span>
              <svg
                className={`w-4 h-4 text-gray-400 dark:text-gray-500 transition-transform flex-shrink-0 ${isOpen ? 'rotate-180' : ''}`}
                viewBox="0 0 16 16"
                fill="none"
                aria-hidden="true"
              >
                <path d="M4 6l4 4 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </button>

            {isOpen && (
              <div className="px-6 pb-4 pt-1 bg-gray-50/50 dark:bg-gray-800/20 border-t border-gray-100 dark:border-gray-800">
                {opCount === 0 ? (
                  <p className="text-xs text-gray-400 dark:text-gray-500">No operations affected.</p>
                ) : (
                  <ul className="flex flex-col gap-1.5">
                    {impact.impactedOperations.map((op, j) => (
                      <li key={j} className="flex items-center gap-2 flex-wrap">
                        <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-bold border ${methodBadgeClass(op.method)}`}>
                          {op.method}
                        </span>
                        <span className="font-mono text-xs text-gray-700 dark:text-gray-300">{op.path}</span>
                        <span className="text-xs text-gray-400 dark:text-gray-500">
                          ({op.usageType === 'REQUEST_BODY' ? 'request body' : op.usageType === 'RESPONSE_BODY' ? 'response body' : op.usageType})
                          {op.mediaType ? ` · ${op.mediaType}` : ''}
                        </span>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            )}
          </li>
        );
      })}
    </ul>
  );
}

export default function SchemaChangesPanel({ schemaDiffs, schemaImpacts }: Props) {
  const isStatic = useStaticReport();
  const [panelOpen, setPanelOpen] = useState(isStatic);
  const [tab, setTab] = useState<Tab>('fields');

  const totalCount = schemaDiffs.length;

  return (
    <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
      {/* Panel toggle */}
      <button
        type="button"
        onClick={() => setPanelOpen((v) => !v)}
        className="w-full bg-gray-50 dark:bg-gray-800/50 border-b border-gray-200 dark:border-gray-800 px-4 py-3 flex items-center justify-between hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
        aria-expanded={panelOpen}
      >
        <div className="flex items-center gap-3">
          <h3 className="text-sm font-semibold text-gray-900 dark:text-white">Schema Changes</h3>
          <span className="text-xs text-gray-400 dark:text-gray-500">root causes</span>
          <span className="text-xs font-semibold text-gray-500 dark:text-gray-400 bg-gray-100 dark:bg-gray-700 border border-gray-200 dark:border-gray-600 px-2 py-0.5 rounded">
            {totalCount}
          </span>
        </div>
        <svg
          className={`w-4 h-4 text-gray-400 dark:text-gray-500 transition-transform ${panelOpen ? 'rotate-180' : ''}`}
          viewBox="0 0 16 16"
          fill="none"
          aria-hidden="true"
        >
          <path d="M4 6l4 4 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </button>

      <div hidden={!panelOpen}>
        {isStatic ? (
          <FieldChangesTab diffs={schemaDiffs} />
        ) : (
          <>
            {/* Tab bar */}
            <div className="flex border-b border-gray-200 dark:border-gray-800 bg-white dark:bg-gray-900">
              {(['fields', 'impact'] as Tab[]).map((t) => (
                <button
                  key={t}
                  type="button"
                  onClick={() => setTab(t)}
                  className={`px-5 py-2.5 text-xs font-semibold border-b-2 transition-colors ${
                    tab === t
                      ? 'border-blue-600 text-blue-600 dark:text-blue-400 dark:border-blue-400'
                      : 'border-transparent text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-300'
                  }`}
                >
                  {t === 'fields' ? `Field Changes (${schemaDiffs.length})` : `Operation Impact (${schemaImpacts.length})`}
                </button>
              ))}
            </div>
            {tab === 'fields' ? (
              <FieldChangesTab diffs={schemaDiffs} />
            ) : (
              <OperationImpactTab impacts={schemaImpacts} />
            )}
          </>
        )}
      </div>
    </div>
  );
}
