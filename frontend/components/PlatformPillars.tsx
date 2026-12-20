import { Search, ShieldCheck, TrendingUp } from 'lucide-react';

const pillars = [
  {
    icon: Search,
    title: 'Understand',
    description:
      'Analyze API changes using semantic diffing, breaking change detection, and contract analysis.',
  },
  {
    icon: ShieldCheck,
    title: 'Govern',
    description:
      'Check for missing operation summaries and operation or parameter descriptions.',
  },
  {
    icon: TrendingUp,
    title: 'Evolve',
    description:
      'Receive actionable recommendations and guidance that help teams safely evolve APIs over time.',
  },
];

export default function PlatformPillars() {
  return (
    <section className="py-16 px-6 bg-gray-50 dark:bg-gray-900/50 border-y border-gray-100 dark:border-gray-800">
      <div className="max-w-5xl mx-auto">
        <div className="text-center mb-10">
          <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Built on Three Core Pillars</h2>
          <p className="mt-2.5 text-gray-500 dark:text-gray-400 text-sm max-w-md mx-auto">
            A structured approach to safe API evolution.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {pillars.map(({ icon: Icon, title, description }) => (
            <div
              key={title}
              className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 p-6 flex flex-col gap-4"
            >
              <div className="flex items-center gap-3">
                <div className="w-9 h-9 rounded-lg bg-blue-50 dark:bg-blue-950 flex items-center justify-center flex-shrink-0">
                  <Icon className="w-4.5 h-4.5 text-blue-600 dark:text-blue-400" strokeWidth={1.75} />
                </div>
                <h3 className="font-bold text-gray-900 dark:text-white text-lg">{title}</h3>
              </div>
              <p className="text-gray-500 dark:text-gray-400 text-sm leading-relaxed">{description}</p>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
