import type { AnalyzeResponse } from '@/types/api';

export async function analyzeChange(
  oldSpec: string,
  newSpec: string,
): Promise<AnalyzeResponse> {
  const response = await fetch('/api/analyze', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ oldSpec, newSpec }),
  });

  if (!response.ok) {
    const text = await response.text().catch(() => '');
    let message: string;
    try {
      const json = JSON.parse(text);
      message = json.error ?? json.message ?? `Request failed (${response.status})`;
    } catch {
      message = text || `Request failed with status ${response.status}`;
    }
    throw new Error(message);
  }

  return response.json() as Promise<AnalyzeResponse>;
}
