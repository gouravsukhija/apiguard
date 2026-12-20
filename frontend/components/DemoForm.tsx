'use client';

import { useRef, useState } from 'react';
import { sampleScenarios } from '@/data/sampleScenarios';

interface DemoFormProps {
  onAnalyze: (oldSpec: string, newSpec: string) => void;
  isLoading: boolean;
  collapsed?: boolean;
  onExpand?: () => void;
}

// ─── Spec input ───────────────────────────────────────────────────────────────

interface SpecInputProps {
  label: string;
  value: string;
  onChange: (v: string) => void;
}

function SpecInput({ label, value, onChange }: SpecInputProps) {
  const [fileError, setFileError] = useState('');
  const fileRef = useRef<HTMLInputElement>(null);

  const handleFile = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (file.size > 2 * 1024 * 1024) {
      setFileError('Choose a file up to 2 MiB.');
      e.target.value = '';
      return;
    }
    setFileError('');
    const reader = new FileReader();
    reader.onload = (ev) => onChange((ev.target?.result as string) ?? '');
    reader.readAsText(file);
    e.target.value = '';
  };

  return (
    <div className="flex flex-col gap-2 flex-1 min-w-0">
      <div className="flex items-center justify-between">
        <span className="text-xs font-semibold text-gray-600 dark:text-gray-400 uppercase tracking-wide">{label}</span>
        <button
          type="button"
          onClick={() => fileRef.current?.click()}
          className="text-xs text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 font-medium transition-colors"
        >
          Upload file
        </button>
        <input
          ref={fileRef}
          type="file"
          accept=".yaml,.yml,.json"
          className="hidden"
          onChange={handleFile}
        />
      </div>
      {fileError && <p role="alert" className="text-sm text-red-600">{fileError}</p>}
      <textarea
        aria-label={label}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={`Paste ${label.toLowerCase()} here (YAML or JSON)…`}
        className="w-full h-64 rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 p-3 text-xs font-mono text-gray-800 dark:text-gray-200 placeholder-gray-400 dark:placeholder-gray-600 focus:outline-none focus:ring-2 focus:ring-blue-500 dark:focus:ring-blue-400 focus:border-transparent resize-none transition-colors"
        spellCheck={false}
      />
    </div>
  );
}

// ─── DemoForm ─────────────────────────────────────────────────────────────────

export default function DemoForm({ onAnalyze, isLoading, collapsed, onExpand }: DemoFormProps) {
  const [oldSpec, setOldSpec] = useState('');
  const [newSpec, setNewSpec] = useState('');
  const [selectedId, setSelectedId] = useState(sampleScenarios[0].id);
  // null = custom specs were submitted; non-null = the scenario id that was submitted
  const [submittedScenarioId, setSubmittedScenarioId] = useState<string | null>(null);

  const isCustom = selectedId === 'custom';
  const selectedScenario = isCustom ? null : (sampleScenarios.find((s) => s.id === selectedId) ?? sampleScenarios[0]);

  const handleLoadScenario = () => {
    if (!selectedScenario) return;
    setOldSpec(selectedScenario.oldSpec);
    setNewSpec(selectedScenario.newSpec);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    // Check if submitted specs match any known scenario
    const matchedScenario = sampleScenarios.find(
      (s) => oldSpec.trim() === s.oldSpec.trim() && newSpec.trim() === s.newSpec.trim()
    );
    if (matchedScenario) {
      setSubmittedScenarioId(matchedScenario.id);
      setSelectedId(matchedScenario.id);
    } else {
      setSubmittedScenarioId(null);
      setSelectedId('custom');
    }
    onAnalyze(oldSpec, newSpec);
  };

  if (collapsed) {
    const submittedScenario = submittedScenarioId
      ? sampleScenarios.find((s) => s.id === submittedScenarioId)
      : null;
    const displayName = submittedScenario ? submittedScenario.name : 'Custom Specifications';

    return (
      <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 px-5 py-3 flex items-center justify-between gap-4">
        <div className="flex items-center gap-3 min-w-0">
          <div className="w-7 h-7 rounded-md bg-green-100 dark:bg-green-900/50 flex items-center justify-center flex-shrink-0">
            <svg className="w-4 h-4 text-green-600 dark:text-green-400" viewBox="0 0 16 16" fill="none" aria-hidden="true">
              <circle cx="8" cy="8" r="6.5" stroke="currentColor" strokeWidth="1.25" />
              <path d="M5 8l2.5 2.5 4-4" stroke="currentColor" strokeWidth="1.25" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
          </div>
          <div className="min-w-0">
            <p className="text-xs font-semibold text-gray-900 dark:text-white truncate">{displayName}</p>
            <p className="text-xs text-gray-400 dark:text-gray-500">Specifications analyzed</p>
          </div>
          {submittedScenario && (
            <span className={`flex-shrink-0 inline-flex items-center px-2 py-0.5 rounded text-xs font-bold border ${
              submittedScenario.expectedRisk === 'HIGH'
                ? 'bg-red-50 dark:bg-red-950/50 text-red-700 dark:text-red-400 border-red-200 dark:border-red-900'
                : 'bg-green-50 dark:bg-green-950/50 text-green-700 dark:text-green-400 border-green-200 dark:border-green-900'
            }`}>
              {submittedScenario.expectedRisk}
            </span>
          )}
        </div>
        <button
          type="button"
          onClick={onExpand}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-gray-300 dark:border-gray-700 text-xs font-medium text-gray-600 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-800 transition-colors flex-shrink-0"
        >
          <svg className="w-3.5 h-3.5" viewBox="0 0 14 14" fill="none" aria-hidden="true">
            <path d="M2 4h10M2 7h10M2 10h6" stroke="currentColor" strokeWidth="1.25" strokeLinecap="round" />
          </svg>
          Edit Specifications
        </button>
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-5">
      {/* Scenario toolbar */}
      <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 px-5 py-3 flex flex-col gap-1.5">
        <span className="text-xs font-semibold text-gray-400 dark:text-gray-500 uppercase tracking-wide">
          Analysis Scenario
        </span>
        <div className="flex flex-wrap items-center gap-3">
          <select
            value={selectedId}
            onChange={(e) => setSelectedId(e.target.value)}
            className="rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 text-sm text-gray-800 dark:text-gray-200 focus:outline-none focus:ring-2 focus:ring-blue-500 dark:focus:ring-blue-400 focus:border-transparent transition-colors"
          >
            {isCustom && <option value="custom">Custom Specifications</option>}
            {sampleScenarios.map((s) => (
              <option key={s.id} value={s.id}>{s.name}</option>
            ))}
          </select>
          <button
            type="button"
            onClick={handleLoadScenario}
            disabled={isLoading || isCustom}
            className="inline-flex items-center px-4 py-2 rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 text-gray-700 dark:text-gray-300 text-sm font-medium hover:bg-gray-50 dark:hover:bg-gray-800 disabled:opacity-60 disabled:cursor-not-allowed transition-colors"
          >
            Load Specifications
          </button>
        </div>
      </div>

      {/* Spec text areas */}
      <div className="flex flex-col md:flex-row gap-4">
        <div className="flex-1 bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 p-5">
          <SpecInput label="Old Specification" value={oldSpec} onChange={setOldSpec} />
        </div>
        <div className="flex-1 bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 p-5">
          <SpecInput label="New Specification" value={newSpec} onChange={setNewSpec} />
        </div>
      </div>

      <div className="flex justify-center">
        <button
          type="submit"
          disabled={isLoading}
          className="inline-flex items-center gap-2 px-8 py-2.5 rounded-lg bg-blue-600 text-white text-sm font-semibold hover:bg-blue-700 active:bg-blue-800 disabled:opacity-60 disabled:cursor-not-allowed transition-colors shadow-sm"
        >
          {isLoading && (
            <svg className="animate-spin h-4 w-4 flex-shrink-0" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
              <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z" />
            </svg>
          )}
          {isLoading ? 'Analyzing…' : 'Analyze API Change'}
        </button>
      </div>
    </form>
  );
}
