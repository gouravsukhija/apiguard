'use client';

import { useState } from 'react';
import type { Suggestion } from '@/types/api';
import { methodBadgeClass } from '@/lib/methodBadge';
import { useStaticReport } from '@/lib/staticReportContext';

interface Props {
  suggestions: Suggestion[];
}

const PRIORITY_ORDER = ['HIGH', 'MEDIUM', 'LOW'] as const;

const priorityBadge: Record<string, string> = {
  HIGH:   'bg-red-50 dark:bg-red-950/50 text-red-700 dark:text-red-400 border-red-200 dark:border-red-900',
  MEDIUM: 'bg-amber-50 dark:bg-amber-950/50 text-amber-700 dark:text-amber-400 border-amber-200 dark:border-amber-900',
  LOW:    'bg-gray-100 dark:bg-gray-800 text-gray-600 dark:text-gray-400 border-gray-200 dark:border-gray-700',
};

function SuggestionRow({ s }: { s: Suggestion }) {
  return (
    <li className="px-4 py-3">
      <div className="flex flex-wrap items-center gap-2 mb-1.5">
        <span className="inline-flex items-center px-1.5 py-0.5 rounded text-xs font-semibold bg-blue-50 dark:bg-blue-950/50 text-blue-700 dark:text-blue-400 border border-blue-200 dark:border-blue-900">
          {s.suggestionType}
        </span>
        {s.scope && (
          <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-semibold border ${
            s.scope === 'ENDPOINT'
              ? 'bg-violet-50 dark:bg-violet-950/50 text-violet-700 dark:text-violet-400 border-violet-200 dark:border-violet-900'
              : 'bg-gray-100 dark:bg-gray-800 text-gray-500 dark:text-gray-400 border-gray-200 dark:border-gray-700'
          }`}>
            {s.scope}
          </span>
        )}
        {s.method && (
          <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-bold border ${methodBadgeClass(s.method)}`}>
            {s.method.toUpperCase()}
          </span>
        )}
      </div>
      {s.path && (
        <p className="text-xs font-mono text-gray-600 dark:text-gray-400 mb-1">{s.path}</p>
      )}
      {s.message && (
        <p className="text-xs text-gray-600 dark:text-gray-400 leading-relaxed">{s.message}</p>
      )}
    </li>
  );
}

export default function SuggestionsPanel({ suggestions }: Props) {
  const isStatic = useStaticReport();
  const [open, setOpen] = useState(isStatic);

  const groups = PRIORITY_ORDER.reduce<Record<string, Suggestion[]>>((acc, p) => {
    acc[p] = suggestions.filter((s) => s.priority === p);
    return acc;
  }, {} as Record<string, Suggestion[]>);
  const ungrouped = suggestions.filter(
    (s) => !s.priority || !(PRIORITY_ORDER as readonly string[]).includes(s.priority)
  );

  return (
    <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
      <button
        type="button"
        onClick={() => setOpen((v) => !v)}
        className="w-full bg-gray-50 dark:bg-gray-800/50 border-b border-gray-200 dark:border-gray-800 px-4 py-3 flex items-center justify-between hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
        aria-expanded={open}
      >
        <div className="flex items-center gap-3">
          <h3 className="text-sm font-semibold text-gray-900 dark:text-white">Recommended Fixes</h3>
          <span className="text-xs font-semibold text-gray-500 dark:text-gray-400 bg-gray-100 dark:bg-gray-700 border border-gray-200 dark:border-gray-600 px-2 py-0.5 rounded">
            {suggestions.length}
          </span>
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
        {suggestions.length === 0 ? (
          <div className="px-6 py-10 flex flex-col items-center gap-2 text-center">
            <svg className="w-6 h-6 text-gray-300 dark:text-gray-600" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path d="M12 2a7 7 0 0 1 7 7c0 3-1.75 5.25-4 6.5V18H9v-2.5C6.75 14.25 5 12 5 9a7 7 0 0 1 7-7Z" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round" />
              <path d="M9 22h6" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" />
            </svg>
            <p className="text-sm text-gray-400 dark:text-gray-500">No suggestions available.</p>
          </div>
        ) : (
          <div>
            {PRIORITY_ORDER.map((priority) => {
              const items = groups[priority];
              if (!items || items.length === 0) return null;
              return (
                <div key={priority}>
                  <div className="px-4 py-2 bg-gray-50 dark:bg-gray-800/40 border-b border-gray-100 dark:border-gray-800 flex items-center gap-2">
                    <span className={`inline-flex items-center px-1.5 py-0.5 rounded text-xs font-bold border ${priorityBadge[priority]}`}>
                      {priority}
                    </span>
                    <span className="text-xs text-gray-500 dark:text-gray-400">
                      Priority · {items.length} item{items.length !== 1 ? 's' : ''}
                    </span>
                  </div>
                  <ul className="divide-y divide-gray-100 dark:divide-gray-800">
                    {items.map((s, i) => <SuggestionRow key={i} s={s} />)}
                  </ul>
                </div>
              );
            })}
            {ungrouped.length > 0 && (
              <ul className="divide-y divide-gray-100 dark:divide-gray-800">
                {ungrouped.map((s, i) => <SuggestionRow key={i} s={s} />)}
              </ul>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
