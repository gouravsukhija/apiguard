#!/usr/bin/env tsx
/**
 * APIGuard CI Report Generator
 *
 * Reads a CiCdAnalysisResultDto JSON file produced by the APIGuard CLI,
 * renders the InvestigationReport React component to static HTML, and writes
 * a self-contained HTML file with inlined Tailwind CSS.
 *
 * Usage (run from the frontend/ directory):
 *   npm run report -- --json <path> [--old <path>] [--new <path>] [--output <path>]
 *
 * Arguments:
 *   --json    Path to the CiCdAnalysisResultDto JSON file (required)
 *   --old     Path to the old OpenAPI spec file (optional — enables SourceDiffPanel)
 *   --new     Path to the new OpenAPI spec file (optional — enables SourceDiffPanel)
 *   --output  Output HTML path (default: apiguard-report.html relative to CWD)
 */

import { randomBytes } from 'node:crypto';
import { statSync, readFileSync, writeFileSync, mkdirSync } from 'node:fs';
import { resolve, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

import React from 'react';
import { renderToStaticMarkup } from 'react-dom/server';
import postcss from 'postcss';
import tailwindcss from 'tailwindcss';
import autoprefixer from 'autoprefixer';

import type { AnalyzeResponse } from '@/types/api';
import type { InvestigationResult } from '@/types/report';
import InvestigationReport from '@/components/InvestigationReport';
import { StaticReportContext } from '@/lib/staticReportContext';

// frontend/scripts/ → resolve frontend/ root
const scriptDir = dirname(fileURLToPath(import.meta.url));
const frontendRoot = resolve(scriptDir, '..');

// --- CLI arg parsing ---

function getArg(flag: string): string | undefined {
  const idx = process.argv.indexOf(flag);
  return idx !== -1 ? process.argv[idx + 1] : undefined;
}

function requireArg(flag: string): string {
  const val = getArg(flag);
  if (!val) {
    process.stderr.write(`Error: ${flag} is required\n`);
    process.exit(2);
  }
  return val;
}

// --- Read inputs ---

const jsonPath = resolve(requireArg('--json'));
const oldSpecArg = getArg('--old');
const newSpecArg = getArg('--new');
const outputPath = resolve(getArg('--output') ?? 'apiguard-report.html');

interface AnalysisSummaryDto {
  overallRiskLevel: string;
  breakingChangeCount: number;
  governanceIssueCount: number;
  highRiskEndpointCount: number;
  endpointImpactCount: number;
  suggestionCount: number;
  hasBreakingChanges: boolean;
}

interface PipelineDecisionDto {
  status: 'PASS' | 'FAIL';
  reasons: string[];
}

interface CiCdDto {
  analyzeResponse: AnalyzeResponse;
  analysisSummary: AnalysisSummaryDto;
  pipelineDecision: PipelineDecisionDto;
  markdownSummary: string;
}

function readBounded(file: string, maxBytes: number): string {
  if (!statSync(file).isFile() || statSync(file).size > maxBytes) throw new Error('Invalid or oversized input.');
  return readFileSync(file, 'utf-8');
}

if (!!oldSpecArg !== !!newSpecArg) throw new Error('Supply both source files or neither.');
const ciResult: CiCdDto = JSON.parse(readBounded(jsonPath, 32 * 1024 * 1024));
const { pipelineDecision: gate, analysisSummary: totals, analyzeResponse: data } = ciResult;
if (!gate || !['PASS', 'FAIL'].includes(gate.status) || !Array.isArray(gate.reasons)
    || !gate.reasons.every((reason) => typeof reason === 'string')
    || !totals || !data || !['LOW', 'HIGH'].includes(totals.overallRiskLevel)
    || ![data.breakingChanges, data.governanceIssues, data.endpointImpacts, data.suggestions].every(Array.isArray)
    || !data.riskSummary || totals.hasBreakingChanges !== (totals.breakingChangeCount > 0)
    || totals.hasBreakingChanges !== data.riskSummary.hasBreakingChanges
    || totals.breakingChangeCount !== data.breakingChanges.length
    || totals.governanceIssueCount !== data.governanceIssues.length
    || totals.endpointImpactCount !== data.endpointImpacts.length
    || totals.suggestionCount !== data.suggestions.length
    || totals.highRiskEndpointCount !== data.endpointImpacts.filter(ep => ep.riskLevel === 'HIGH').length
    || totals.overallRiskLevel !== data.riskSummary.riskLevel
    || totals.breakingChangeCount !== data.riskSummary.breakingChangeCount
    || totals.governanceIssueCount !== data.riskSummary.governanceIssueCount
    || (gate.status === 'FAIL') !== (totals.breakingChangeCount > 0 || totals.highRiskEndpointCount > 0 || totals.overallRiskLevel === 'HIGH')) {
  throw new Error('Invalid or inconsistent APIGuard result.');
}

const result: InvestigationResult = {
  metadata: {
    generatedAt: new Date().toISOString(),
    generatedBy: 'apiguard-ci',
    reportVersion: '1',
  },
  analysis: ciResult.analyzeResponse,
  pipelineDecision: gate,
  artifacts:
    oldSpecArg && newSpecArg
      ? {
          oldSpec: readBounded(resolve(oldSpecArg), 2 * 1024 * 1024),
          newSpec: readBounded(resolve(newSpecArg), 2 * 1024 * 1024),
        }
      : undefined,
};

// --- Render the report component to static HTML ---
// StaticReportContext=true makes all collapsible panels start open and render
// all tab content at once (no tab switching) so the downloaded file is complete.
const reportHtml = renderToStaticMarkup(
  React.createElement(
    StaticReportContext.Provider,
    { value: true },
    React.createElement(InvestigationReport, { result })
  )
);

// --- Helpers ---

function escapeHtml(s: unknown): string {
  return String(s ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

// --- Async main — postcss requires await, top-level await needs ESM ---
async function main() {
  // Generate Tailwind CSS.
  // Pass `from` pointing inside frontendRoot so tailwindcss walks up and finds
  // frontend/tailwind.config.ts automatically — no inline config needed.
  const cssResult = await postcss([
    tailwindcss(),
    autoprefixer,
  ]).process('@tailwind base;\n@tailwind components;\n@tailwind utilities;', {
    from: resolve(frontendRoot, '_report.css'),
  });

  // Assemble the final self-contained HTML document
  const decision = ciResult.pipelineDecision.status;
  const s = ciResult.analysisSummary;
  const summaryText = s
    ? `API risk: ${s.overallRiskLevel} — ${s.breakingChangeCount} breaking change${s.breakingChangeCount !== 1 ? 's' : ''}, ${s.governanceIssueCount} governance issue${s.governanceIssueCount !== 1 ? 's' : ''}, ${s.endpointImpactCount} endpoint${s.endpointImpactCount !== 1 ? 's' : ''} affected`
    : '';
  const summary = escapeHtml(summaryText);
  const generatedAt = new Date(result.metadata.generatedAt).toUTCString();
  const badgeClass =
    decision === 'PASS'
      ? 'bg-green-100 dark:bg-green-900/40 text-green-700 dark:text-green-300 border border-green-200 dark:border-green-800'
      : 'bg-red-100 dark:bg-red-900/40 text-red-700 dark:text-red-300 border border-red-200 dark:border-red-800';

  const nonce = randomBytes(18).toString('base64');
  const html = `<!DOCTYPE html>
<html lang="en">
<head>
  <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; script-src 'nonce-${nonce}'; base-uri 'none'; form-action 'none'">
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>APIGuard Report — ${decision}</title>
  <style>
${cssResult.css}
[data-tab-btn][data-active=false]{border-bottom-color:transparent!important;color:rgb(107 114 128)!important;}
[data-tab-btn][data-active=true]{border-bottom-color:rgb(37 99 235)!important;color:rgb(37 99 235)!important;}
@media(prefers-color-scheme:dark){
  [data-tab-btn][data-active=false]{color:rgb(156 163 175)!important;}
  [data-tab-btn][data-active=true]{border-bottom-color:rgb(96 165 250)!important;color:rgb(96 165 250)!important;}
}
  </style>
</head>
<body class="bg-gray-50 dark:bg-gray-950 text-gray-900 dark:text-white min-h-screen">
  <nav class="bg-white dark:bg-gray-950 border-b border-gray-200 dark:border-gray-800 px-6 py-3 flex items-center justify-between">
    <span class="text-sm font-bold tracking-tight">APIGuard</span>
    <span class="text-xs text-gray-400 dark:text-gray-500 font-medium">API Change Intelligence</span>
    <span class="text-xs text-gray-400 dark:text-gray-500">${escapeHtml(generatedAt)}</span>
  </nav>
  <main class="max-w-5xl mx-auto px-6 py-8 flex flex-col gap-6">
    <div class="flex items-start justify-between gap-4">
      <div>
        <h1 class="text-xl font-bold tracking-tight">API Change Analysis</h1>
        <p class="mt-1 text-gray-500 dark:text-gray-400 text-sm">${summary}</p>
      </div>
      <span class="flex-shrink-0 inline-flex items-center px-3 py-1 rounded-lg text-sm font-bold ${badgeClass}">
        ${decision}
      </span>
    </div>
    ${reportHtml}
  </main>
  <script nonce="${nonce}">
    (function(){
      document.addEventListener('click',function(e){
        // Expand/collapse panels
        var btn=e.target&&e.target.closest?e.target.closest('button[aria-expanded]'):null;
        if(btn){
          var expanded=btn.getAttribute('aria-expanded')==='true';
          btn.setAttribute('aria-expanded',String(!expanded));
          var panel=btn.nextElementSibling;
          if(panel){expanded?panel.setAttribute('hidden',''):panel.removeAttribute('hidden');}
          var svg=btn.querySelector('svg');
          if(svg){svg.style.transform=expanded?'rotate(0deg)':'rotate(180deg)';}
          return;
        }
        // Tab switching
        var tabBtn=e.target&&e.target.closest?e.target.closest('[data-tab-btn]'):null;
        if(tabBtn){
          var tabId=tabBtn.getAttribute('data-tab-btn');
          var container=tabBtn.closest('[data-tab-container]');
          if(!container)return;
          container.querySelectorAll('[data-tab-btn]').forEach(function(b){b.setAttribute('data-active',b===tabBtn?'true':'false');});
          container.querySelectorAll('[data-tab-panel]').forEach(function(p){p.getAttribute('data-tab-panel')===tabId?p.removeAttribute('hidden'):p.setAttribute('hidden','');});
        }
      });
    })();
  </script>
</body>
</html>`;

  mkdirSync(dirname(outputPath), { recursive: true });
  writeFileSync(outputPath, html, { encoding: 'utf-8', flag: 'wx' });
  process.stdout.write(`Report written to: ${outputPath}\n`);
}

main().catch((err: unknown) => {
  const detail = err instanceof Error ? (err.stack ?? err.message) : String(err);
  process.stderr.write(detail + '\n');
  process.exit(1);
});
