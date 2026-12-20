const current = [
  'Semantic Diffing',
  'Breaking Change Detection',
  'Governance Validation',
  'Risk Classification',
  'Schema and endpoint impact',
  'CI reports and recommendations',
];

const manualReview = [
  'Authentication and authorization changes',
  'Inline request and response schemas',
  'Constraint and media type changes',
  'OpenAPI 3.1 and external references',
  'Actual runtime consumer usage',
];

function CheckIcon() {
  return (
    <svg className="w-4 h-4 text-blue-600 dark:text-blue-400 flex-shrink-0" viewBox="0 0 16 16" fill="none" aria-hidden="true">
      <circle cx="8" cy="8" r="7.5" stroke="currentColor" strokeOpacity="0.3" />
      <path d="M5 8l2 2 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function ClockIcon() {
  return (
    <svg className="w-4 h-4 text-gray-400 flex-shrink-0" viewBox="0 0 16 16" fill="none" aria-hidden="true">
      <circle cx="8" cy="8" r="7.5" stroke="currentColor" strokeOpacity="0.3" />
      <path d="M8 5v3.5l2 1" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" />
    </svg>
  );
}

export default function Roadmap() {
  return (
    <section className="py-16 px-6 bg-gray-50 dark:bg-gray-900/50 border-y border-gray-100 dark:border-gray-800">
      <div className="max-w-4xl mx-auto">
        <div className="text-center mb-10">
          <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Coverage</h2>
          <p className="mt-2.5 text-gray-500 dark:text-gray-400 text-sm max-w-md mx-auto">
            What the engine checks and what still needs your review.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 p-6">
            <div className="flex items-center gap-2 mb-5">
              <span className="inline-flex items-center px-2 py-0.5 rounded text-xs font-semibold bg-blue-50 dark:bg-blue-950 text-blue-700 dark:text-blue-400 border border-blue-100 dark:border-blue-900">
                Live
              </span>
              <h3 className="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                Current Capabilities
              </h3>
            </div>
            <ul className="flex flex-col gap-3">
              {current.map((item) => (
                <li key={item} className="flex items-center gap-3 text-sm text-gray-700 dark:text-gray-300">
                  <CheckIcon />
                  {item}
                </li>
              ))}
            </ul>
          </div>

          <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 p-6">
            <div className="flex items-center gap-2 mb-5">
              <span className="inline-flex items-center px-2 py-0.5 rounded text-xs font-semibold bg-gray-100 dark:bg-gray-800 text-gray-500 dark:text-gray-400 border border-gray-200 dark:border-gray-700">
                Manual
              </span>
              <h3 className="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                Review separately
              </h3>
            </div>
            <ul className="flex flex-col gap-3">
              {manualReview.map((item) => (
                <li key={item} className="flex items-center gap-3 text-sm text-gray-500 dark:text-gray-400">
                  <ClockIcon />
                  {item}
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    </section>
  );
}
