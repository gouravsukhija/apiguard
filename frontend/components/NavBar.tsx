'use client';

import Link from 'next/link';

export default function NavBar() {
  const scrollToEarlyAccess = () => {
    document.getElementById('early-access')?.scrollIntoView({ behavior: 'smooth' });
  };

  return (
    <header className="sticky top-0 z-50 w-full border-b border-gray-200 bg-white/95 backdrop-blur-sm dark:bg-gray-950/95 dark:border-gray-800">
      <div className="max-w-5xl mx-auto px-6 h-14 flex items-center justify-between gap-4">
        <Link href="/" className="flex items-center gap-2 flex-shrink-0">
          <span className="font-bold text-gray-900 dark:text-white tracking-tight">APIGuard</span>
          <span className="hidden sm:inline-flex text-xs font-semibold text-blue-600 bg-blue-50 dark:bg-blue-950 dark:text-blue-400 px-1.5 py-0.5 rounded border border-blue-100 dark:border-blue-900">
            BETA
          </span>
        </Link>

        <div className="flex items-center gap-3">
          <button
            onClick={scrollToEarlyAccess}
            className="hidden sm:block text-sm text-gray-500 hover:text-gray-900 dark:text-gray-400 dark:hover:text-gray-100 transition-colors font-medium"
          >
            Early Access
          </button>
          <Link
            href="/demo"
            className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-sm font-semibold transition-colors"
          >
            Try Demo
          </Link>
        </div>
      </div>
    </header>
  );
}
