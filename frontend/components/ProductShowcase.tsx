'use client';

import { useState } from 'react';

function MockUI() {
  return (
    <div className="w-full bg-gray-50 dark:bg-gray-900 p-6 flex flex-col gap-4" style={{ minHeight: '340px' }}>
      {/* Risk header mock */}
      <div className="bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 overflow-hidden">
        <div className="bg-red-50 dark:bg-red-950/50 border-b border-red-100 dark:border-red-900 px-5 py-3 flex items-center justify-between">
          <span className="text-sm font-semibold text-gray-800 dark:text-gray-200">Risk Summary</span>
          <span className="text-xs font-bold px-2 py-0.5 rounded bg-red-100 dark:bg-red-900 text-red-700 dark:text-red-300 border border-red-200 dark:border-red-800">HIGH</span>
        </div>
        <div className="px-5 py-4 grid grid-cols-3 gap-4">
          {[['3', 'Breaking Changes'], ['2', 'Governance Issues'], ['5', 'Suggestions']].map(([v, l]) => (
            <div key={l} className="text-center">
              <p className="text-xl font-bold text-gray-900 dark:text-white">{v}</p>
              <p className="text-xs text-gray-400 dark:text-gray-500 mt-0.5">{l}</p>
            </div>
          ))}
        </div>
      </div>

      {/* Two panel mocks */}
      <div className="grid grid-cols-2 gap-4">
        {[
          { label: 'Breaking Changes', color: 'red', count: 3, items: [['ENDPOINT_REMOVED', 'DELETE /users/{id}'], ['PARAMETER_REMOVED', 'GET /products']] },
          { label: 'Governance Issues', color: 'yellow', count: 2, items: [['MISSING_DESCRIPTION', 'POST /orders'], ['MISSING_SUMMARY', 'GET /items']] },
        ].map(({ label, color, count, items }) => (
          <div key={label} className="bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 overflow-hidden">
            <div className={`bg-${color}-50 dark:bg-${color}-950/30 border-b border-${color}-100 dark:border-${color}-900 px-4 py-2.5 flex items-center justify-between`}>
              <span className="text-xs font-semibold text-gray-800 dark:text-gray-200">{label}</span>
              <span className={`text-xs font-bold px-1.5 py-0.5 rounded bg-${color}-100 dark:bg-${color}-900 text-${color}-700 dark:text-${color}-300 border border-${color}-200 dark:border-${color}-800`}>{count}</span>
            </div>
            <ul className="divide-y divide-gray-100 dark:divide-gray-700">
              {items.map(([type, path]) => (
                <li key={path} className="px-4 py-2.5 flex flex-col gap-0.5">
                  <span className={`text-xs font-semibold text-${color}-700 dark:text-${color}-400`}>{type}</span>
                  <span className="text-xs font-mono text-gray-500 dark:text-gray-400">{path}</span>
                </li>
              ))}
            </ul>
          </div>
        ))}
      </div>
    </div>
  );
}

export default function ProductShowcase() {
  const [imgFailed, setImgFailed] = useState(false);

  return (
    <section className="py-12 px-6 border-b border-gray-100 dark:border-gray-800 bg-gray-50 dark:bg-gray-900/30">
      <div className="max-w-5xl mx-auto">
        <div className="text-center mb-6">
          <h2 className="text-2xl font-bold text-gray-900 dark:text-white">
            See API Evolution Intelligence in Action
          </h2>
          <p className="mt-2 text-gray-500 dark:text-gray-400 text-sm max-w-xl mx-auto">
            Risk classification, breaking change detection, governance findings, and
            actionable recommendations — all in one analysis.
          </p>
        </div>

        <div className="rounded-xl overflow-hidden border border-gray-200 dark:border-gray-700 shadow-md">
          {imgFailed ? (
            <MockUI />
          ) : (
            /* eslint-disable-next-line @next/next/no-img-element */
            <img
              src="/product-screenshot.png"
              alt="APIGuard analysis results — risk summary, breaking changes, governance issues, and actionable suggestions"
              className="w-full h-auto block"
              style={{ maxHeight: '560px', objectFit: 'cover', objectPosition: 'top' }}
              onError={() => setImgFailed(true)}
            />
          )}
        </div>
      </div>
    </section>
  );
}
