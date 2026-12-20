'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { DiffEditor } from '@monaco-editor/react';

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

export default function SourceDiffPage() {
  const [oldSpec, setOldSpec] = useState('');
  const [newSpec, setNewSpec] = useState('');
  const monacoTheme = useSystemTheme();

  useEffect(() => {
    try {
      setOldSpec(sessionStorage.getItem('apiguard_old_spec') ?? '');
      setNewSpec(sessionStorage.getItem('apiguard_new_spec') ?? '');
    } catch {
      // sessionStorage unavailable in some environments
    }
  }, []);

  const oldVersion = oldSpec ? extractVersion(oldSpec) : null;
  const newVersion = newSpec ? extractVersion(newSpec) : null;

  return (
    <div className="h-screen flex flex-col overflow-hidden bg-gray-50 dark:bg-gray-950">
      {/* Nav */}
      <nav className="flex-none bg-white/95 dark:bg-gray-950/95 backdrop-blur-sm border-b border-gray-200 dark:border-gray-800 px-6 py-3 flex items-center justify-between">
        <Link
          href="/"
          className="text-sm font-bold text-gray-900 dark:text-white hover:text-blue-600 dark:hover:text-blue-400 transition-colors"
        >
          APIGuard
        </Link>
        <span className="text-xs text-gray-400 dark:text-gray-500 font-medium">
          API Evolution Intelligence
        </span>
        <Link
          href="/demo"
          className="inline-flex items-center gap-1 text-xs text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200 transition-colors"
        >
          <svg className="w-3.5 h-3.5" viewBox="0 0 14 14" fill="none" aria-hidden="true">
            <path d="M9 11L5 7l4-4" stroke="currentColor" strokeWidth="1.25" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
          Investigation
        </Link>
      </nav>

      {/* Page header */}
      <div className="flex-none px-6 py-3 bg-white dark:bg-gray-900 border-b border-gray-100 dark:border-gray-800/50 flex items-center gap-4">
        <div className="min-w-0">
          <h1 className="text-sm font-bold text-gray-900 dark:text-white tracking-tight">Source Diff</h1>
          <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5">
            OpenAPI specifications used to generate the current analysis. Read-only.
          </p>
        </div>
        {(oldVersion || newVersion) && (
          <div className="flex items-center gap-2 ml-auto flex-shrink-0">
            {oldVersion && (
              <span className="font-mono text-xs px-2 py-0.5 rounded border border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-800 text-gray-500 dark:text-gray-400">
                v{oldVersion}
              </span>
            )}
            {oldVersion && newVersion && (
              <svg className="w-3 h-3 text-gray-400" viewBox="0 0 12 12" fill="none" aria-hidden="true">
                <path d="M2 6h8M7 3l3 3-3 3" stroke="currentColor" strokeWidth="1.25" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            )}
            {newVersion && (
              <span className="font-mono text-xs px-2 py-0.5 rounded border border-blue-200 dark:border-blue-800 bg-blue-50 dark:bg-blue-950/50 text-blue-600 dark:text-blue-400">
                v{newVersion}
              </span>
            )}
          </div>
        )}
      </div>

      {/* Monaco diff editor */}
      <div className="flex-1 min-h-0">
        {oldSpec || newSpec ? (
          <DiffEditor
            height="100%"
            language="yaml"
            original={oldSpec}
            modified={newSpec}
            theme={monacoTheme}
            options={{
              readOnly: true,
              renderSideBySide: true,
              minimap: { enabled: false },
              scrollBeyondLastLine: false,
              fontSize: 13,
              lineNumbers: 'on',
              wordWrap: 'off',
              originalEditable: false,
              diffWordWrap: 'off',
              renderOverviewRuler: false,
              scrollbar: { verticalScrollbarSize: 8, horizontalScrollbarSize: 8 },
            }}
          />
        ) : (
          <div className="h-full flex flex-col items-center justify-center gap-3 text-center px-6">
            <div className="w-12 h-12 rounded-full bg-gray-100 dark:bg-gray-800 flex items-center justify-center">
              <svg className="w-6 h-6 text-gray-400 dark:text-gray-500" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                <path d="M5 2.5L2 7l3 4.5M9 2.5l3 4.5-3 4.5" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </div>
            <p className="text-sm font-medium text-gray-500 dark:text-gray-400">No specifications available</p>
            <p className="text-xs text-gray-400 dark:text-gray-500 max-w-xs leading-relaxed">
              Run an analysis from the{' '}
              <Link href="/demo" className="text-blue-500 hover:underline">investigation page</Link>
              {' '}first, then open Source Diff.
            </p>
          </div>
        )}
      </div>
    </div>
  );
}
