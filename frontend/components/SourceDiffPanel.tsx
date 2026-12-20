'use client';

import { useStaticReport } from '@/lib/staticReportContext';

import { lazy, Suspense, useState, useEffect } from 'react';

// React.lazy + Suspense is portable across any React 18+ host (Next.js, Vite, VS Code WebView).
// In a server-render pass (Next.js SSR, static HTML generation) React renders the Suspense
// fallback instead of Monaco, so the report stays functional without browser APIs.
// In the browser Monaco loads on first panel open — no cost until the user expands the panel.
const MonacoDiffEditor = lazy(() =>
  import('@monaco-editor/react').then((m) => ({ default: m.DiffEditor }))
);

function extractVersion(yaml: string): string | null {
  const m = /^\s+version:\s*['"]?(.+?)['"]?\s*$/m.exec(yaml);
  return m ? m[1] : null;
}

function useSystemTheme(): 'vs-dark' | 'light' {
  const [theme, setTheme] = useState<'vs-dark' | 'light'>('vs-dark');
  useEffect(() => {
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    setTheme(mq.matches ? 'vs-dark' : 'light');
    const handler = (e: MediaQueryListEvent) => setTheme(e.matches ? 'vs-dark' : 'light');
    mq.addEventListener('change', handler);
    return () => mq.removeEventListener('change', handler);
  }, []);
  return theme;
}

// Shown while Monaco loads in the browser, and permanently in server-rendered HTML.
function RawDiffFallback({ oldSpec, newSpec }: { oldSpec: string; newSpec: string }) {
  return (
    <div className="grid grid-cols-2 divide-x divide-gray-200 dark:divide-gray-700 overflow-hidden" style={{ height: 520 }}>
      {([
        { label: 'Old Specification', content: oldSpec },
        { label: 'New Specification', content: newSpec },
      ] as const).map(({ label, content }) => (
        <div key={label} className="flex flex-col min-w-0 overflow-hidden">
          <p className="px-4 py-2 text-xs font-semibold text-gray-400 dark:text-gray-500 uppercase tracking-wide border-b border-gray-100 dark:border-gray-800 flex-none">
            {label}
          </p>
          <pre className="flex-1 px-4 py-3 text-xs font-mono text-gray-600 dark:text-gray-400 overflow-auto leading-relaxed whitespace-pre bg-gray-50/50 dark:bg-gray-800/20">
            {content}
          </pre>
        </div>
      ))}
    </div>
  );
}

interface Props {
  oldSpec: string;
  newSpec: string;
}

export default function SourceDiffPanel({ oldSpec, newSpec }: Props) {
  const isStatic = useStaticReport();
  const [open, setOpen] = useState(isStatic);
  const theme = useSystemTheme();

  const oldVersion = extractVersion(oldSpec);
  const newVersion = extractVersion(newSpec);

  return (
    <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
      <button
        type="button"
        onClick={() => setOpen((v) => !v)}
        className="w-full bg-gray-50 dark:bg-gray-800/50 border-b border-gray-200 dark:border-gray-800 px-4 py-3 flex items-center justify-between hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
        aria-expanded={open}
      >
        <div className="flex items-center gap-3">
          <h3 className="text-sm font-semibold text-gray-900 dark:text-white">Source Diff</h3>
          {oldVersion && newVersion && (
            <div className="flex items-center gap-2">
              <span className="font-mono text-xs px-2 py-0.5 rounded border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 text-gray-500 dark:text-gray-400">
                v{oldVersion}
              </span>
              <svg className="w-3 h-3 text-gray-400" viewBox="0 0 12 12" fill="none" aria-hidden="true">
                <path d="M2 6h8M7 3l3 3-3 3" stroke="currentColor" strokeWidth="1.25" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
              <span className="font-mono text-xs px-2 py-0.5 rounded border border-blue-200 dark:border-blue-800 bg-blue-50 dark:bg-blue-950/50 text-blue-600 dark:text-blue-400">
                v{newVersion}
              </span>
            </div>
          )}
          <span className="text-xs text-gray-400 dark:text-gray-500">OpenAPI specifications</span>
        </div>
        <svg
          className={`w-4 h-4 text-gray-400 dark:text-gray-500 transition-transform flex-shrink-0 ${open ? 'rotate-180' : ''}`}
          viewBox="0 0 16 16"
          fill="none"
          aria-hidden="true"
        >
          <path d="M4 6l4 4 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </button>

      {isStatic ? <RawDiffFallback oldSpec={oldSpec} newSpec={newSpec} /> : open && (
        <Suspense fallback={<RawDiffFallback oldSpec={oldSpec} newSpec={newSpec} />}>
          <MonacoDiffEditor
            height={520}
            language="yaml"
            original={oldSpec}
            modified={newSpec}
            theme={theme}
            options={{
              readOnly: true,
              renderSideBySide: true,
              minimap: { enabled: false },
              scrollBeyondLastLine: false,
              fontSize: 12,
              lineNumbers: 'on',
              wordWrap: 'off',
              originalEditable: false,
              diffWordWrap: 'off',
              renderOverviewRuler: false,
              scrollbar: { verticalScrollbarSize: 8, horizontalScrollbarSize: 8 },
            }}
          />
        </Suspense>
      )}
    </div>
  );
}
