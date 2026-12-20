const cards = [
  {
    title: 'Compatibility Risks',
    description: 'Identify breaking changes before they impact consumers.',
  },
  {
    title: 'Governance Findings',
    description: 'Enforce API standards and quality requirements.',
  },
  {
    title: 'Recommended Actions',
    description: 'Receive actionable guidance for safe API evolution.',
  },
  {
    title: 'Overall Risk Level',
    description: 'Understand release risk at a glance.',
  },
];

export default function ExecutiveRiskAssessment() {
  return (
    <section className="py-14 px-6 bg-white">
      <div className="max-w-5xl mx-auto">
        <div className="text-center mb-10">
          <h2 className="text-3xl font-bold text-gray-900">Executive API Risk Assessment</h2>
          <p className="mt-3 text-gray-500 text-base max-w-2xl mx-auto">
            APIGuard summarizes API evolution risk by identifying breaking changes, governance
            violations, and recommended actions before deployment.
          </p>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          {cards.map((card) => (
            <div
              key={card.title}
              className="rounded-xl border border-gray-200 p-6 flex flex-col gap-2"
            >
              <h3 className="font-semibold text-gray-900 text-sm">{card.title}</h3>
              <p className="text-gray-500 text-xs leading-relaxed">{card.description}</p>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
