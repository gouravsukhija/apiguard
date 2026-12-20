function Bone({ className }: { className?: string }) {
  return (
    <div className={`rounded bg-gray-200 dark:bg-gray-700/60 animate-pulse ${className ?? ''}`} />
  );
}

export default function LoadingState() {
  return (
    <div className="flex flex-col gap-5" aria-label="Analyzing…" aria-busy="true">
      {/* Deployment banner skeleton */}
      <div className="rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
        <div className="flex flex-col sm:flex-row sm:items-center gap-5 px-6 py-5 bg-gray-50 dark:bg-gray-800/30">
          <div className="flex items-center gap-4 flex-1">
            <Bone className="w-10 h-10 rounded-lg flex-shrink-0" />
            <div className="flex flex-col gap-2">
              <Bone className="h-4 w-36" />
              <Bone className="h-3 w-64" />
            </div>
          </div>
          <div className="hidden sm:flex items-center gap-6 pl-6 border-l border-gray-200 dark:border-gray-700">
            {[0, 1, 2, 3].map((i) => (
              <div key={i} className="flex flex-col items-center gap-1.5">
                <Bone className="h-5 w-6" />
                <Bone className="h-3 w-14" />
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Endpoint panel skeleton */}
      <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
        <div className="px-4 py-3 border-b border-gray-100 dark:border-gray-800 flex items-center justify-between">
          <Bone className="h-4 w-36" />
          <Bone className="h-5 w-6 rounded" />
        </div>
        <ul className="divide-y divide-gray-100 dark:divide-gray-800">
          {[0, 1, 2].map((i) => (
            <li key={i} className="flex items-center gap-3 px-4 py-3">
              <Bone className="w-14 h-5 rounded" />
              <Bone className="flex-1 h-3 max-w-xs" />
              <div className="flex items-center gap-1.5 ml-auto">
                <Bone className="w-5 h-5 rounded" />
                <Bone className="w-10 h-5 rounded" />
                <Bone className="w-4 h-4" />
              </div>
            </li>
          ))}
        </ul>
      </div>

      {/* Two smaller panels */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {[0, 1].map((k) => (
          <div key={k} className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
            <div className="px-4 py-3 border-b border-gray-100 dark:border-gray-800 flex items-center justify-between">
              <Bone className="h-4 w-24" />
              <Bone className="h-5 w-6 rounded" />
            </div>
            <div className="divide-y divide-gray-100 dark:divide-gray-800">
              {[0, 1, 2].map((i) => (
                <div key={i} className="px-4 py-3 flex flex-col gap-2">
                  <div className="flex gap-2">
                    <Bone className="h-4 w-16 rounded" />
                    <Bone className="h-4 w-20 rounded" />
                  </div>
                  <Bone className="h-3 w-full max-w-[220px]" />
                </div>
              ))}
            </div>
          </div>
        ))}
      </div>

      {/* Collapsed accordion skeletons */}
      {[0, 1].map((i) => (
        <div key={i} className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
          <div className="px-4 py-3 flex items-center justify-between">
            <div className="flex items-center gap-3">
              <Bone className="h-4 w-28" />
              <Bone className="h-3 w-20" />
            </div>
            <Bone className="h-4 w-4" />
          </div>
        </div>
      ))}

      <p className="text-center text-xs text-gray-400 dark:text-gray-500">Analyzing API evolution…</p>
    </div>
  );
}
