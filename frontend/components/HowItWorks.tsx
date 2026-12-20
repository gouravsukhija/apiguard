const steps = [
  { label: 'Upload OpenAPI specifications', detail: 'Paste or upload YAML/JSON specs' },
  { label: 'Analyze API evolution', detail: 'Semantic diff and risk classification' },
  { label: 'Review risks and findings', detail: 'Breaking changes, governance, suggestions' },
  { label: 'Ship with confidence', detail: 'Informed decisions before deployment' },
];

export default function HowItWorks() {
  return (
    <section className="py-16 px-6 bg-white dark:bg-gray-950">
      <div className="max-w-4xl mx-auto">
        <div className="text-center mb-10">
          <h2 className="text-2xl font-bold text-gray-900 dark:text-white">How It Works</h2>
          <p className="mt-2.5 text-gray-500 dark:text-gray-400 text-sm max-w-md mx-auto">
            Four steps from specification to safe deployment.
          </p>
        </div>

        {/* Desktop: horizontal flow */}
        <div className="hidden lg:flex items-start gap-0">
          {steps.map((step, i) => (
            <div key={step.label} className="flex items-start flex-1">
              <div className="flex flex-col items-center flex-1 gap-3 px-4">
                <div className="relative">
                  <div className="w-9 h-9 rounded-full bg-blue-600 text-white flex items-center justify-center text-sm font-bold flex-shrink-0 shadow-sm">
                    {i + 1}
                  </div>
                  {i < steps.length - 1 && (
                    <div className="absolute top-4.5 left-full w-full h-px bg-gray-200 dark:bg-gray-700" style={{ width: 'calc(100% + 2rem)' }} />
                  )}
                </div>
                <div className="text-center">
                  <p className="text-sm text-gray-800 dark:text-gray-200 font-semibold leading-snug">{step.label}</p>
                  <p className="text-xs text-gray-400 dark:text-gray-500 mt-0.5">{step.detail}</p>
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Mobile / tablet: vertical flow */}
        <div className="lg:hidden flex flex-col gap-0">
          {steps.map((step, i) => (
            <div key={step.label} className="flex gap-4">
              <div className="flex flex-col items-center flex-shrink-0">
                <div className="w-9 h-9 rounded-full bg-blue-600 text-white flex items-center justify-center text-sm font-bold shadow-sm">
                  {i + 1}
                </div>
                {i < steps.length - 1 && (
                  <div className="w-px flex-1 bg-gray-200 dark:bg-gray-700 my-1 min-h-[1.5rem]" />
                )}
              </div>
              <div className="pb-6 pt-1.5">
                <p className="text-sm text-gray-800 dark:text-gray-200 font-semibold leading-snug">{step.label}</p>
                <p className="text-xs text-gray-400 dark:text-gray-500 mt-0.5">{step.detail}</p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
