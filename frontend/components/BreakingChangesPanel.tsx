import type { BreakingChange } from '@/types/api';
import { methodBadgeClass } from '@/lib/methodBadge';

interface Props {
  breakingChanges: BreakingChange[];
}

export default function BreakingChangesPanel({ breakingChanges }: Props) {
  return (
    <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
      <div className="bg-red-50 dark:bg-red-950/40 border-b border-red-100 dark:border-red-900 px-6 py-4 flex items-center justify-between">
        <h3 className="text-sm font-semibold text-gray-900 dark:text-white">Breaking Changes</h3>
        <span className="text-xs font-semibold text-red-700 dark:text-red-400 bg-red-100 dark:bg-red-900 border border-red-200 dark:border-red-800 px-2 py-0.5 rounded">
          {breakingChanges.length}
        </span>
      </div>

      {breakingChanges.length === 0 ? (
        <div className="px-6 py-8 flex flex-col items-center gap-2 text-center">
          <svg className="w-6 h-6 text-gray-300 dark:text-gray-600" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="1.5" />
            <path d="M8 12l3 3 5-5" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
          <p className="text-sm text-gray-400 dark:text-gray-500">No breaking changes detected.</p>
        </div>
      ) : (
        <ul className="divide-y divide-gray-100 dark:divide-gray-800">
          {breakingChanges.map((bc, i) => (
            <li key={i} className="px-6 py-4">
              <div className="flex flex-wrap items-center gap-2 mb-2">
                <span className="inline-flex items-center px-2 py-0.5 rounded text-xs font-semibold bg-red-50 dark:bg-red-950/50 text-red-700 dark:text-red-400 border border-red-200 dark:border-red-900">
                  {bc.type}
                </span>
                {bc.method && (
                  <span className={`inline-flex items-center px-2 py-0.5 rounded text-xs font-semibold border ${methodBadgeClass(bc.method)}`}>
                    {bc.method.toUpperCase()}
                  </span>
                )}
                {bc.entityType && (
                  <span className="text-xs text-gray-400 dark:text-gray-500">{bc.entityType}</span>
                )}
              </div>
              {bc.path && (
                <p className="text-xs font-mono text-gray-700 dark:text-gray-300 mb-1">{bc.path}</p>
              )}
              {bc.description && (
                <p className="text-xs text-gray-500 dark:text-gray-400 leading-relaxed">{bc.description}</p>
              )}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
