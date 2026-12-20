'use client';

import Link from 'next/link';

const capabilities = [
  'Breaking Change Detection',
  'Governance Validation',
  'Risk Classification',
];

export default function Hero() {
  const scrollToEarlyAccess = () => {
    document.getElementById('early-access')?.scrollIntoView({ behavior: 'smooth' });
  };

  return (
    <section
      className="relative overflow-hidden border-b border-gray-100 dark:border-gray-800 py-16 px-6"
      style={{
        background:
          'radial-gradient(ellipse 80% 60% at 50% -10%, #dbeafe 0%, #f0f7ff 40%, #ffffff 100%)',
      }}
    >
      <div
        className="absolute left-1/2 top-8 -translate-x-1/2 w-72 h-20 rounded-full pointer-events-none"
        style={{ background: '#3b82f6', opacity: 0.06, filter: 'blur(52px)' }}
        aria-hidden="true"
      />

      <div className="relative max-w-3xl mx-auto text-center">
        <div className="inline-flex items-center bg-blue-50 border border-blue-100 text-blue-700 text-xs font-semibold px-3 py-1 rounded-full mb-5 tracking-wide uppercase">
          API Evolution Intelligence Platform
        </div>

        <h1 className="text-5xl font-bold text-gray-900 tracking-tight leading-tight mb-4">
          Understand, Govern,<br className="hidden sm:block" /> and Evolve Your APIs
        </h1>

        <p className="text-base text-gray-500 leading-relaxed max-w-xl mx-auto mb-8">
          Analyze API changes, detect compatibility risks, enforce governance standards,
          and receive actionable recommendations before deployment.
        </p>

        <div className="flex flex-col sm:flex-row gap-3 justify-center mb-10">
          <Link
            href="/demo"
            className="inline-flex items-center justify-center px-6 py-2.5 rounded-lg bg-blue-600 text-white text-sm font-semibold hover:bg-blue-700 transition-colors shadow-sm"
          >
            Try the Demo
          </Link>
          <button
            onClick={scrollToEarlyAccess}
            className="inline-flex items-center justify-center px-6 py-2.5 rounded-lg border border-gray-300 bg-white text-gray-700 text-sm font-semibold hover:bg-gray-50 transition-colors"
          >
            Request Early Access
          </button>
        </div>

        <div className="flex flex-col sm:flex-row items-center justify-center gap-3 sm:gap-6">
          {capabilities.map((cap) => (
            <div key={cap} className="flex items-center gap-1.5 text-xs text-gray-500">
              <svg
                className="w-3.5 h-3.5 text-blue-500 flex-shrink-0"
                viewBox="0 0 14 14"
                fill="none"
                aria-hidden="true"
              >
                <circle cx="7" cy="7" r="6.5" stroke="currentColor" strokeOpacity="0.25" />
                <path
                  d="M4.5 7l2 2 3-3"
                  stroke="currentColor"
                  strokeWidth="1.25"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                />
              </svg>
              <span>{cap}</span>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
