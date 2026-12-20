'use client';

const inputClass =
  'w-full rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-4 py-2.5 text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-colors';

const labelClass = 'block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5';

export default function EarlyAccess() {
  return (
    <section id="early-access" className="py-16 px-6 bg-white dark:bg-gray-950">
      <div className="max-w-md mx-auto">
        <div className="text-center mb-8">
          <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Request Early Access</h2>
          <p className="mt-2.5 text-gray-500 dark:text-gray-400 text-sm">
            Join the waitlist and be among the first teams to use APIGuard.
          </p>
        </div>

        <form onSubmit={(e) => e.preventDefault()} className="flex flex-col gap-4">
          <div>
            <label htmlFor="ea-name" className={labelClass}>Name</label>
            <input
              id="ea-name"
              type="text"
              placeholder="Your name"
              autoComplete="name"
              className={inputClass}
            />
          </div>

          <div>
            <label htmlFor="ea-email" className={labelClass}>Work Email</label>
            <input
              id="ea-email"
              type="email"
              placeholder="you@company.com"
              autoComplete="email"
              className={inputClass}
            />
          </div>

          <div>
            <label htmlFor="ea-company" className={labelClass}>Company</label>
            <input
              id="ea-company"
              type="text"
              placeholder="Your company"
              autoComplete="organization"
              className={inputClass}
            />
          </div>

          <button
            type="submit"
            className="mt-2 w-full rounded-lg bg-blue-600 px-6 py-2.5 text-sm font-semibold text-white hover:bg-blue-700 active:bg-blue-800 transition-colors shadow-sm"
          >
            Request Early Access
          </button>

          <p className="text-center text-xs text-gray-400 dark:text-gray-500">
            No spam. Unsubscribe at any time.
          </p>
        </form>
      </div>
    </section>
  );
}
