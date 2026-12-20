export default function Footer() {
  return (
    <footer className="bg-gray-50 dark:bg-gray-900 border-t border-gray-200 dark:border-gray-800 py-10 px-6">
      <div className="max-w-5xl mx-auto flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="flex flex-col items-center sm:items-start gap-0.5">
          <span className="text-sm font-bold text-gray-900 dark:text-white">APIGuard</span>
          <span className="text-xs text-gray-400 dark:text-gray-500">API Evolution Intelligence Platform</span>
        </div>

        <p className="text-xs text-gray-400 dark:text-gray-500" suppressHydrationWarning>
          &copy; {new Date().getFullYear()} APIGuard. All rights reserved.
        </p>
      </div>
    </footer>
  );
}
