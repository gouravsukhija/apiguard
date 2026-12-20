'use client';

import { useState } from 'react';
import type { EndpointImpact, SchemaImpactDetail, BreakingChange, GovernanceIssue } from '@/types/api';
import { methodBadgeClass } from '@/lib/methodBadge';
import { changeTypeClass } from '@/lib/changeTypeClass';
import { humanizeChangeType } from '@/lib/humanizeChangeType';
import { useStaticReport } from '@/lib/staticReportContext';

type EndpointTab = 'breaking' | 'schema' | 'governance';

const severityClass: Record<string, string> = {
  HIGH:   'bg-red-50 dark:bg-red-950/50 text-red-700 dark:text-red-400 border-red-200 dark:border-red-900',
  MEDIUM: 'bg-amber-50 dark:bg-amber-950/50 text-amber-700 dark:text-amber-400 border-amber-200 dark:border-amber-900',
  LOW:    'bg-blue-50 dark:bg-blue-950/50 text-blue-700 dark:text-blue-400 border-blue-200 dark:border-blue-900',
};

function EmptyTabState({ message }: { message: string }) {
  return (
    <div className="flex items-center gap-2 px-4 py-4">
      <svg className="w-4 h-4 text-gray-300 dark:text-gray-600 flex-shrink-0" viewBox="0 0 16 16" fill="none" aria-hidden="true">
        <circle cx="8" cy="8" r="6.5" stroke="currentColor" strokeWidth="1.25" />
        <path d="M5.5 8l2 2 3-3" stroke="currentColor" strokeWidth="1.25" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
      <p className="text-xs text-gray-400 dark:text-gray-500">{message}</p>
    </div>
  );
}

function SchemaImpactRows({ impacts, heading }: { impacts: SchemaImpactDetail[]; heading: string }) {
  if (impacts.length === 0) return null;
  return (
    <div>
      <p className="px-4 pt-3 pb-1.5 text-xs font-semibold text-gray-400 dark:text-gray-500 uppercase tracking-wide">{heading}</p>
      <div className="overflow-x-auto">
        <table className="w-full text-xs min-w-[360px]">
          <tbody className="divide-y divide-gray-100 dark:divide-gray-800">
            {impacts.map((d, i) => {
              const leaf = d.propertyPath?.split('.').pop() ?? d.propertyPath ?? '—';
              return (
                <tr key={i} className="hover:bg-gray-50/60 dark:hover:bg-gray-800/20 transition-colors">
                  <td className="px-4 py-2 font-mono text-gray-500 dark:text-gray-400 whitespace-nowrap w-32">{d.schemaName}</td>
                  <td className="px-4 py-2 font-mono text-gray-700 dark:text-gray-300 whitespace-nowrap">{leaf}</td>
                  <td className="px-4 py-2 whitespace-nowrap">
                    <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-semibold border ${changeTypeClass(d.changeType)}`}>
                      {humanizeChangeType(d.changeType)}
                    </span>
                  </td>
                  <td className="px-4 py-2 text-gray-500 dark:text-gray-400">{d.description ?? '—'}</td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function BreakingTab({
  items,
  requestImpacts,
  responseImpacts,
}: {
  items: BreakingChange[];
  requestImpacts: SchemaImpactDetail[];
  responseImpacts: SchemaImpactDetail[];
}) {
  const schemaBreakers = [
    ...requestImpacts.filter((d) => d.breaking),
    ...responseImpacts.filter((d) => d.breaking),
  ];

  if (items.length === 0 && schemaBreakers.length === 0)
    return <EmptyTabState message="No breaking changes for this endpoint." />;

  return (
    <ul className="divide-y divide-gray-100 dark:divide-gray-800">
      {items.map((bc, i) => (
        <li key={i} className="px-4 py-3">
          <p className="text-xs font-semibold text-red-700 dark:text-red-400 mb-1 leading-snug">
            {humanizeChangeType(bc.type)}
          </p>
          {bc.description && (
            <p className="text-xs text-gray-600 dark:text-gray-400 leading-relaxed">{bc.description}</p>
          )}
        </li>
      ))}
      {schemaBreakers.map((d, i) => (
        <li key={`sb-${i}`} className="px-4 py-3">
          <p className="text-xs font-semibold text-red-700 dark:text-red-400 mb-1 leading-snug">
            {humanizeChangeType(d.changeType)}
          </p>
          {d.description && (
            <p className="text-xs text-gray-600 dark:text-gray-400 leading-relaxed">{d.description}</p>
          )}
        </li>
      ))}
    </ul>
  );
}

function SchemaTab({ requestImpacts, responseImpacts }: { requestImpacts: SchemaImpactDetail[]; responseImpacts: SchemaImpactDetail[] }) {
  if (requestImpacts.length === 0 && responseImpacts.length === 0) {
    return <EmptyTabState message="No schema impacts for this endpoint." />;
  }
  return (
    <div className="pb-2">
      <SchemaImpactRows impacts={requestImpacts} heading="Request Body" />
      <SchemaImpactRows impacts={responseImpacts} heading="Response Body" />
    </div>
  );
}

function GovernanceTab({ items }: { items: GovernanceIssue[] }) {
  if (items.length === 0) return <EmptyTabState message="No governance issues for this endpoint." />;
  return (
    <ul className="divide-y divide-gray-100 dark:divide-gray-800">
      {items.map((gi, i) => (
        <li key={i} className="flex flex-wrap items-start gap-2 px-4 py-3">
          {gi.severity && (
            <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-semibold border whitespace-nowrap flex-shrink-0 ${
              severityClass[gi.severity] ?? 'bg-gray-100 dark:bg-gray-800 text-gray-600 dark:text-gray-400 border-gray-200 dark:border-gray-700'
            }`}>
              {gi.severity}
            </span>
          )}
          <span className="inline-flex items-center px-1.5 py-0.5 rounded text-xs font-semibold bg-amber-50 dark:bg-amber-950/50 text-amber-700 dark:text-amber-400 border border-amber-200 dark:border-amber-900 whitespace-nowrap flex-shrink-0">
            {gi.ruleId}
          </span>
          {gi.message && (
            <span className="text-xs text-gray-600 dark:text-gray-400 leading-relaxed">{gi.message}</span>
          )}
        </li>
      ))}
    </ul>
  );
}

function countBadge(n: number, color: 'red' | 'amber' | 'blue') {
  if (n === 0) return null;
  const cls = {
    red:   'bg-red-100 dark:bg-red-900/60 text-red-700 dark:text-red-400',
    amber: 'bg-amber-100 dark:bg-amber-900/60 text-amber-700 dark:text-amber-400',
    blue:  'bg-blue-100 dark:bg-blue-900/60 text-blue-700 dark:text-blue-400',
  }[color];
  return (
    <span className={`inline-flex items-center justify-center min-w-[1.25rem] h-5 px-1.5 rounded text-xs font-bold ${cls}`}>
      {n}
    </span>
  );
}

function EndpointRow({ ep }: { ep: EndpointImpact }) {
  const schemaCount = ep.requestImpacts.length + ep.responseImpacts.length;
  const defaultTab: EndpointTab =
    ep.breakingChanges.length > 0 ? 'breaking'
    : schemaCount > 0 ? 'schema'
    : 'governance';

  const isStatic = useStaticReport();
  const [isOpen, setIsOpen] = useState(isStatic);
  const [activeTab, setActiveTab] = useState<EndpointTab>(defaultTab);

  const isHigh = ep.riskLevel === 'HIGH';
  const isPathRemoved = ep.method === '*';

  const schemaBreakersCount = [
    ...ep.requestImpacts,
    ...ep.responseImpacts,
  ].filter((d) => d.breaking).length;

  const handleToggle = () => {
    if (!isOpen) setActiveTab(defaultTab);
    setIsOpen((v) => !v);
  };

  const tabs: Array<{ id: EndpointTab; label: string; count: number; color: 'red' | 'blue' | 'amber' }> = [
    { id: 'breaking',   label: 'Breaking',   count: ep.breakingChanges.length + schemaBreakersCount, color: 'red' },
    { id: 'schema',     label: 'Schema',     count: schemaCount,                                       color: 'blue' },
    { id: 'governance', label: 'Governance', count: ep.governanceIssues.length,                        color: 'amber' },
  ];

  return (
    <li>
      <button
        type="button"
        onClick={handleToggle}
        aria-expanded={isOpen}
        className="w-full flex items-center gap-3 px-4 py-3 text-left hover:bg-gray-50 dark:hover:bg-gray-800/50 transition-colors"
      >
        {isPathRemoved ? (
          <span className="inline-flex items-center justify-center px-1.5 py-0.5 rounded text-xs font-bold border w-20 text-center flex-shrink-0 bg-red-50 text-red-700 border-red-200 dark:bg-red-950 dark:text-red-400 dark:border-red-800">
            REMOVED
          </span>
        ) : (
          <span className={`inline-flex items-center justify-center px-1.5 py-0.5 rounded text-xs font-bold border w-14 text-center flex-shrink-0 ${methodBadgeClass(ep.method)}`}>
            {ep.method}
          </span>
        )}
        <span className={`flex-1 text-xs font-mono truncate ${isPathRemoved ? 'text-red-500 dark:text-red-400 line-through' : 'text-gray-700 dark:text-gray-300'}`}>
          {ep.path}
        </span>
        <div className="flex items-center gap-1.5 flex-shrink-0">
          {countBadge(ep.breakingChanges.length + schemaBreakersCount, 'red')}
          {countBadge(schemaCount, 'blue')}
          {countBadge(ep.governanceIssues.length, 'amber')}
          <span className={`ml-1 inline-flex items-center px-1.5 py-0.5 rounded text-xs font-bold border flex-shrink-0 ${
            isHigh
              ? 'bg-red-50 dark:bg-red-950/50 text-red-700 dark:text-red-400 border-red-200 dark:border-red-900'
              : 'bg-emerald-50 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-400 border-emerald-200 dark:border-emerald-900'
          }`}>
            {isHigh ? 'HIGH' : 'OK'}
          </span>
          <svg
            className={`w-4 h-4 text-gray-400 dark:text-gray-500 transition-transform flex-shrink-0 ml-1 ${isOpen ? 'rotate-180' : ''}`}
            viewBox="0 0 16 16"
            fill="none"
            aria-hidden="true"
          >
            <path d="M4 6l4 4 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
        </div>
      </button>

      <div hidden={!isOpen} className="border-t border-gray-100 dark:border-gray-800">
        {isStatic ? (
          // Static HTML report: render tabs with data-* attrs so vanilla JS can switch them
          <div data-tab-container="">
            <div className="flex border-b border-gray-100 dark:border-gray-800 bg-gray-50/80 dark:bg-gray-800/20">
              {tabs.map((tab) => {
                const badgeCls =
                  tab.color === 'red'   ? 'bg-red-100 dark:bg-red-900/60 text-red-700 dark:text-red-400'
                  : tab.color === 'amber' ? 'bg-amber-100 dark:bg-amber-900/60 text-amber-700 dark:text-amber-400'
                  : 'bg-blue-100 dark:bg-blue-900/60 text-blue-700 dark:text-blue-400';
                const isDefault = tab.id === defaultTab;
                return (
                  <button
                    key={tab.id}
                    type="button"
                    data-tab-btn={tab.id}
                    data-active={String(isDefault)}
                    className={`px-4 py-2 text-xs font-semibold flex items-center gap-1.5 border-b-2 transition-colors ${
                      isDefault
                        ? 'border-blue-600 dark:border-blue-400 text-blue-600 dark:text-blue-400'
                        : 'border-transparent text-gray-500 dark:text-gray-400'
                    }`}
                  >
                    {tab.label}
                    {tab.count > 0 && (
                      <span className={`inline-flex items-center justify-center min-w-[1rem] h-4 px-1 rounded text-xs font-bold ${badgeCls}`}>
                        {tab.count}
                      </span>
                    )}
                  </button>
                );
              })}
            </div>
            <div className="bg-white dark:bg-gray-900/40">
              <div data-tab-panel="breaking" hidden={defaultTab !== 'breaking'}>
                <BreakingTab items={ep.breakingChanges} requestImpacts={ep.requestImpacts} responseImpacts={ep.responseImpacts} />
              </div>
              <div data-tab-panel="schema" hidden={defaultTab !== 'schema'}>
                <SchemaTab requestImpacts={ep.requestImpacts} responseImpacts={ep.responseImpacts} />
              </div>
              <div data-tab-panel="governance" hidden={defaultTab !== 'governance'}>
                <GovernanceTab items={ep.governanceIssues} />
              </div>
            </div>
          </div>
        ) : (
          <>
            {/* Tab bar */}
            <div className="flex border-b border-gray-100 dark:border-gray-800 bg-gray-50/80 dark:bg-gray-800/20">
              {tabs.map((tab) => {
                const badgeCls =
                  tab.color === 'red'   ? 'bg-red-100 dark:bg-red-900/60 text-red-700 dark:text-red-400'
                  : tab.color === 'amber' ? 'bg-amber-100 dark:bg-amber-900/60 text-amber-700 dark:text-amber-400'
                  : 'bg-blue-100 dark:bg-blue-900/60 text-blue-700 dark:text-blue-400';
                return (
                  <button
                    key={tab.id}
                    type="button"
                    onClick={() => setActiveTab(tab.id)}
                    className={`px-4 py-2 text-xs font-semibold flex items-center gap-1.5 border-b-2 transition-colors ${
                      activeTab === tab.id
                        ? 'border-blue-600 dark:border-blue-400 text-blue-600 dark:text-blue-400'
                        : 'border-transparent text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-300'
                    }`}
                  >
                    {tab.label}
                    {tab.count > 0 && (
                      <span className={`inline-flex items-center justify-center min-w-[1rem] h-4 px-1 rounded text-xs font-bold ${badgeCls}`}>
                        {tab.count}
                      </span>
                    )}
                  </button>
                );
              })}
            </div>
            {/* Tab content */}
            <div className="bg-white dark:bg-gray-900/40">
              {activeTab === 'breaking'   && <BreakingTab items={ep.breakingChanges} requestImpacts={ep.requestImpacts} responseImpacts={ep.responseImpacts} />}
              {activeTab === 'schema'     && <SchemaTab requestImpacts={ep.requestImpacts} responseImpacts={ep.responseImpacts} />}
              {activeTab === 'governance' && <GovernanceTab items={ep.governanceIssues} />}
            </div>
          </>
        )}
      </div>
    </li>
  );
}

export default function EndpointImpactPanel({ endpointImpacts }: { endpointImpacts: EndpointImpact[] }) {
  return (
    <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
      <div className="px-4 py-3 border-b border-gray-100 dark:border-gray-800 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <h3 className="text-sm font-semibold text-gray-900 dark:text-white">Affected Endpoints</h3>
          <span className="text-xs text-gray-400 dark:text-gray-500">· click to investigate</span>
        </div>
        <span className="text-xs font-semibold text-gray-500 dark:text-gray-400 bg-gray-100 dark:bg-gray-800 border border-gray-200 dark:border-gray-700 px-2 py-0.5 rounded">
          {endpointImpacts.length}
        </span>
      </div>

      {endpointImpacts.length === 0 ? (
        <div className="px-6 py-10 flex flex-col items-center gap-2 text-center">
          <svg className="w-6 h-6 text-gray-300 dark:text-gray-600" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="1.5" />
            <path d="M8 12l3 3 5-5" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
          <p className="text-sm text-gray-400 dark:text-gray-500">No endpoints were impacted by these changes.</p>
        </div>
      ) : (
        <ul className="divide-y divide-gray-100 dark:divide-gray-800">
          {endpointImpacts.map((ep) => (
            <EndpointRow key={`${ep.method}:${ep.path}`} ep={ep} />
          ))}
        </ul>
      )}
    </div>
  );
}
