import type { AnalyzeResponse, EndpointImpact } from '@/types/api';

/**
 * ENDPOINT_REMOVED breaking changes carry method=null (path-level event).
 * The backend's EndpointImpactSummaryService skips them via its null-method
 * guard, so they never appear in endpointImpacts[]. We synthesise the missing
 * entries here so the Affected Endpoints panel can surface them.
 *
 * Extracted from demo/page.tsx so any rendering environment (web, CI, VS Code)
 * can apply the same transform before passing impacts to EndpointImpactPanel.
 */
export function enrichImpacts(result: AnalyzeResponse): EndpointImpact[] {
  const impacts = result.endpointImpacts ?? [];
  const existingPaths = new Set(impacts.map((e) => e.path));

  const synthetic = (result.breakingChanges ?? [])
    .filter((bc) => bc.type === 'ENDPOINT_REMOVED' && bc.path && !bc.method)
    .filter((bc) => !existingPaths.has(bc.path!))
    .map((bc) => ({
      path: bc.path!,
      method: '*',
      requestImpacts:   [],
      responseImpacts:  [],
      governanceIssues: [],
      breakingChanges:  [bc],
      riskLevel:        'HIGH' as const,
    }));

  return [...synthetic, ...impacts];
}
