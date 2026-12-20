import { ArrowLeftRight, ShieldAlert, ShieldCheck, Activity, Lightbulb } from 'lucide-react';

const features = [
  {
    Icon: ArrowLeftRight,
    title: 'Semantic Diff Analysis',
    description:
      'Detect meaningful API changes at the structural level — endpoints, methods, parameters, and types.',
  },
  {
    Icon: ShieldAlert,
    title: 'Breaking Change Detection',
    description:
      'Automatically classify which changes break backward compatibility for existing consumers.',
  },
  {
    Icon: ShieldCheck,
    title: 'Governance Validation',
    description:
      'Validate API specifications against organizational standards: descriptions, summaries, and naming rules.',
  },
  {
    Icon: Activity,
    title: 'Risk Classification',
    description:
      'Summarize overall API change risk as HIGH or LOW with a count of detected issues.',
  },
  {
    Icon: Lightbulb,
    title: 'API Recommendations',
    description:
      'Receive prioritized, actionable suggestions for resolving risks and improving API quality.',
  },
];

export default function Features() {
  return (
    <section className="py-16 px-6 bg-white dark:bg-gray-950">
      <div className="max-w-5xl mx-auto">
        <div className="text-center mb-10">
          <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Platform Features</h2>
          <p className="mt-2.5 text-gray-500 dark:text-gray-400 text-sm max-w-md mx-auto">
            Everything you need to ship API changes with confidence.
          </p>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {features.map(({ Icon, title, description }) => (
            <div
              key={title}
              className="rounded-xl border border-gray-200 dark:border-gray-800 bg-white dark:bg-gray-900 p-5 flex flex-col gap-3 hover:border-blue-200 dark:hover:border-blue-800 hover:shadow-sm transition-all"
            >
              <div className="w-8 h-8 rounded-lg bg-blue-50 dark:bg-blue-950 flex items-center justify-center flex-shrink-0">
                <Icon className="w-4 h-4 text-blue-600 dark:text-blue-400" strokeWidth={1.75} />
              </div>
              <div>
                <h3 className="font-semibold text-gray-900 dark:text-white text-sm mb-1">{title}</h3>
                <p className="text-gray-500 dark:text-gray-400 text-xs leading-relaxed">{description}</p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
