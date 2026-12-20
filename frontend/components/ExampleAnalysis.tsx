const breakingChanges = [
  { type: 'METHOD_REMOVED', path: '/orders', method: 'DELETE' },
  { type: 'PARAMETER_REQUIRED_CHANGED', path: '/orders/{id}', method: 'GET' },
];

const governanceIssues = [
  { rule: 'MISSING_OPERATION_SUMMARY', path: '/orders' },
  { rule: 'MISSING_OPERATION_DESCRIPTION', path: '/orders/{id}' },
];

const suggestions = [
  { priority: 'HIGH', text: 'Consider bumping the API version — breaking changes detected.' },
  { priority: 'MEDIUM', text: 'Add a summary to /orders to improve discoverability.' },
];

function Badge({ label, color }: { label: string; color: 'red' | 'yellow' | 'blue' | 'gray' }) {
  const cls = {
    red: 'bg-red-50 text-red-700 border-red-200',
    yellow: 'bg-yellow-50 text-yellow-700 border-yellow-200',
    blue: 'bg-blue-50 text-blue-700 border-blue-200',
    gray: 'bg-gray-50 text-gray-600 border-gray-200',
  }[color];
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded text-xs font-semibold border ${cls}`}>
      {label}
    </span>
  );
}

export default function ExampleAnalysis() {
  return (
    <section className="py-20 px-6 bg-white">
      <div className="max-w-4xl mx-auto">
        <div className="text-center mb-14">
          <h2 className="text-3xl font-bold text-gray-900">Example Analysis</h2>
          <p className="mt-3 text-gray-500 text-base max-w-xl mx-auto">
            A sample of what APIGuard surfaces when you analyze an API change.
          </p>
        </div>

        {/* Summary panel */}
        <div className="rounded-xl border border-gray-200 overflow-hidden mb-6">
          <div className="bg-gray-50 border-b border-gray-200 px-6 py-4 flex items-center justify-between">
            <span className="text-sm font-semibold text-gray-700">Analysis Summary</span>
            <Badge label="HIGH RISK" color="red" />
          </div>
          <div className="px-6 py-5 grid grid-cols-3 gap-6 text-center">
            <div>
              <p className="text-2xl font-bold text-gray-900">2</p>
              <p className="text-xs text-gray-500 mt-1">Breaking Changes</p>
            </div>
            <div>
              <p className="text-2xl font-bold text-gray-900">2</p>
              <p className="text-xs text-gray-500 mt-1">Governance Issues</p>
            </div>
            <div>
              <p className="text-2xl font-bold text-gray-900">2</p>
              <p className="text-xs text-gray-500 mt-1">Suggestions</p>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {/* Breaking changes */}
          <div className="rounded-xl border border-gray-200 overflow-hidden">
            <div className="bg-red-50 border-b border-red-100 px-5 py-3">
              <span className="text-xs font-semibold text-red-700 uppercase tracking-wide">Breaking Changes</span>
            </div>
            <ul className="divide-y divide-gray-100">
              {breakingChanges.map((bc) => (
                <li key={bc.type + bc.path} className="px-5 py-4">
                  <Badge label={bc.type} color="red" />
                  <p className="text-xs text-gray-500 mt-1.5 font-mono">{bc.path}</p>
                </li>
              ))}
            </ul>
          </div>

          {/* Governance issues */}
          <div className="rounded-xl border border-gray-200 overflow-hidden">
            <div className="bg-yellow-50 border-b border-yellow-100 px-5 py-3">
              <span className="text-xs font-semibold text-yellow-700 uppercase tracking-wide">Governance Issues</span>
            </div>
            <ul className="divide-y divide-gray-100">
              {governanceIssues.map((gi) => (
                <li key={gi.rule + gi.path} className="px-5 py-4">
                  <Badge label={gi.rule.replace('MISSING_', '')} color="yellow" />
                  <p className="text-xs text-gray-500 mt-1.5 font-mono">{gi.path}</p>
                </li>
              ))}
            </ul>
          </div>

          {/* Suggestions */}
          <div className="rounded-xl border border-gray-200 overflow-hidden">
            <div className="bg-blue-50 border-b border-blue-100 px-5 py-3">
              <span className="text-xs font-semibold text-blue-700 uppercase tracking-wide">Suggestions</span>
            </div>
            <ul className="divide-y divide-gray-100">
              {suggestions.map((s) => (
                <li key={s.text} className="px-5 py-4 flex flex-col gap-2">
                  <Badge label={s.priority} color={s.priority === 'HIGH' ? 'red' : 'blue'} />
                  <p className="text-xs text-gray-600 leading-relaxed">{s.text}</p>
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    </section>
  );
}
