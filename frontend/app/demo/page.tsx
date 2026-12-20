'use client';

import { useState } from 'react';
import Link from 'next/link';
import { analyzeChange } from '@/services/apiClient';
import type { InvestigationResult } from '@/types/report';
import DemoForm from '@/components/DemoForm';
import LoadingState from '@/components/LoadingState';
import ErrorBanner from '@/components/ErrorBanner';
import InvestigationReport from '@/components/InvestigationReport';

type Status = 'idle' | 'loading' | 'success' | 'error';

function userFriendlyError(err: unknown): string {
  if (err instanceof Error) {
    const msg = err.message;
    if (msg.includes('503') || msg.includes('unavailable') || msg.includes('fetch'))
      return 'Backend unavailable. Please ensure the APIGuard server is running on port 8080.';
    if (msg.includes('400') || msg.includes('Invalid'))
      return 'Invalid OpenAPI specification. Please check your input and try again.';
    if (msg.length > 0) return msg;
  }
  return 'An unexpected error occurred. Please try again.';
}

export default function DemoPage() {
  const [status, setStatus] = useState<Status>('idle');
  const [result, setResult] = useState<InvestigationResult | null>(null);
  const [errorMsg, setErrorMsg] = useState<string>('');
  const [specsCollapsed, setSpecsCollapsed] = useState(false);

  const handleAnalyze = async (oldSpec: string, newSpec: string) => {
    if (!oldSpec.trim() || !newSpec.trim()) {
      setStatus('error');
      setErrorMsg('Both specifications are required. Please paste or upload your OpenAPI specs.');
      return;
    }
    if ([oldSpec, newSpec].some(spec => new Blob([spec]).size > 2 * 1024 * 1024)) {
      setStatus('error');
      setErrorMsg('Each specification must be 2 MiB or smaller.');
      return;
    }
    setStatus('loading');
    setResult(null);
    setErrorMsg('');
    try {
      const data = await analyzeChange(oldSpec, newSpec);

      const investigationResult: InvestigationResult = {
        metadata: {
          generatedAt:   new Date().toISOString(),
          generatedBy:   'apiguard-web',
          reportVersion: '1',
        },
        analysis:  data,
        artifacts: { oldSpec, newSpec },
      };
      setResult(investigationResult);
      setStatus('success');
      setSpecsCollapsed(true);

      // Limit source comparison to this browser tab.
      try {
        sessionStorage.setItem('apiguard_old_spec', oldSpec);
        sessionStorage.setItem('apiguard_new_spec', newSpec);
      } catch { /* storage unavailable */ }
    } catch (err) {
      setErrorMsg(userFriendlyError(err));
      setStatus('error');
    }
  };

  const isCollapsed = specsCollapsed && status === 'success';

  return (
    <div className="min-h-screen bg-gray-50 dark:bg-gray-950">
      {/* Nav */}
      <nav className="sticky top-0 z-50 bg-white/95 dark:bg-gray-950/95 backdrop-blur-sm border-b border-gray-200 dark:border-gray-800 px-6 py-3 flex items-center justify-between">
        <Link
          href="/"
          className="text-sm font-bold text-gray-900 dark:text-white hover:text-blue-600 dark:hover:text-blue-400 transition-colors"
        >
          APIGuard
        </Link>
        <span className="text-xs text-gray-400 dark:text-gray-500 font-medium">API Change Intelligence</span>
        <Link
          href="/"
          className="inline-flex items-center gap-1 text-xs text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200 transition-colors"
        >
          <svg className="w-3.5 h-3.5" viewBox="0 0 14 14" fill="none" aria-hidden="true">
            <path d="M9 11L5 7l4-4" stroke="currentColor" strokeWidth="1.25" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
          Home
        </Link>
      </nav>

      <main className="max-w-5xl mx-auto px-6 py-8 flex flex-col gap-6">
        {/* Page header */}
        <div className="flex items-start justify-between gap-4">
          <div>
            <h1 className="text-xl font-bold text-gray-900 dark:text-white tracking-tight">API Change Analysis</h1>
            <p className="mt-1 text-gray-500 dark:text-gray-400 text-sm">
              Compare two OpenAPI specifications to detect breaking changes, governance violations, and deployment risks.
            </p>
          </div>
          {status === 'success' && result && (
            <Link
              href="/demo/source-diff"
              className="flex-shrink-0 inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 text-xs font-medium text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200 hover:bg-gray-50 dark:hover:bg-gray-800 transition-colors"
            >
              <svg className="w-3.5 h-3.5" viewBox="0 0 14 14" fill="none" aria-hidden="true">
                <path d="M5 2.5L2 7l3 4.5M9 2.5l3 4.5-3 4.5" stroke="currentColor" strokeWidth="1.25" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
              View Source Diff
            </Link>
          )}
        </div>

        {/* Spec input — collapses after analysis */}
        <DemoForm
          onAnalyze={handleAnalyze}
          isLoading={status === 'loading'}
          collapsed={isCollapsed}
          onExpand={() => setSpecsCollapsed(false)}
        />

        {status === 'loading' && <LoadingState />}

        {status === 'error' && <ErrorBanner message={errorMsg} />}

        {/* Investigation Report — single portable component, no logic here */}
        {status === 'success' && result && (
          <InvestigationReport result={result} />
        )}
      </main>
    </div>
  );
}
