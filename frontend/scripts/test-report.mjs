import { spawnSync } from 'node:child_process';
import { mkdtempSync, readFileSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import assert from 'node:assert/strict';

const dir = mkdtempSync(join(tmpdir(), 'apiguard-report-'));
const run = spawnSync('java', ['-jar', '../backend/target/apiguard-0.0.1-SNAPSHOT.jar',
  'analyze', '--old', '../backend/specs/fail-old.yaml', '--new', '../backend/specs/fail-new.yaml',
  '--output', 'json'], { encoding: 'utf8' });
assert.equal(run.status, 1, run.stderr);
const result = JSON.parse(run.stdout);
const file = join(dir, 'result.json');
const output = join(dir, 'report.html');
const marker = '<b>untrusted & text</b>';
result.pipelineDecision.reasons.push(marker);
writeFileSync(file, JSON.stringify(result));
const spec = join(dir, 'input.yaml');
writeFileSync(spec, marker);
function report(...args) {
  return spawnSync(process.execPath, ['node_modules/tsx/dist/cli.mjs', '--tsconfig', 'scripts/tsconfig.json',
    'scripts/generate-report.tsx', '--json', file, '--output', output, ...args], { encoding: 'utf8' });
}
const rendered = report('--old', spec, '--new', spec);
assert.equal(rendered.status, 0, rendered.stderr);
const html = readFileSync(output, 'utf8');
assert.ok(!html.includes(marker));
const nonce = html.match(/script-src 'nonce-([^']+)'/);
assert.ok(nonce && html.includes('<script nonce="' + nonce[1] + '">'));
assert.equal(html.match(/<script\b/g)?.length, 1);
assert.ok(html.includes('&lt;b&gt;untrusted &amp; text&lt;/b&gt;'));
for (const text of ['Deployment Blocked', 'Recommended Fixes', 'Old Specification', 'New Specification']) {
  assert.ok(html.includes(text), text);
}
result.pipelineDecision.status = 'UNKNOWN';
writeFileSync(file, JSON.stringify(result));
assert.match(report().stderr, /Invalid or inconsistent/);
console.log('Report rendering, escaping and invalid decision checks passed.');
