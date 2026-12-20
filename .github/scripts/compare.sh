#!/usr/bin/env bash
set -euo pipefail
input=$(mktemp -d)
out="$RUNNER_TEMP/apiguard-output"
mkdir -m 700 "$out"
stage_spec() {
  local file
  file=$(realpath -e -- "$1")
  [[ "$file" == "$GITHUB_WORKSPACE/"* && -f "$file" && "$file" =~ \.(yaml|yml|json)$ ]] || exit 2
  [[ $(stat -c %s "$file") -le 2097152 ]] || exit 2
  cp -- "$file" "$input/$2"
}
stage_spec "$OLD_SPEC" old
stage_spec "$NEW_SPEC" new
run=(docker run --rm --network none --read-only --tmpfs /tmp:rw,nosuid,nodev,size=128m
     --memory 1g --cpus 2 --pids-limit 256 --cap-drop ALL --security-opt no-new-privileges
     --user "$(id -u):$(id -g)" -e HOME=/tmp -v "$out:/out")
code=0
"${run[@]}" -v "$input:/in:ro" apiguard:ci analyze --old /in/old --new /in/new \
  --output summary --save-json /out/result.json || code=$?
[[ $code == 0 || $code == 1 ]] || exit 2
decision=$(jq -er '.pipelineDecision.status' "$out/result.json")
[[ "$code:$decision" == 0:PASS || "$code:$decision" == 1:FAIL ]] || exit 2
"${run[@]}" apiguard:ci report --json /out/result.json --output /out/report.html
test -s "$out/report.html"
echo "decision=$decision" >> "$GITHUB_OUTPUT"
jq -r '"## API Change Analysis ? " + .pipelineDecision.status,
  (.analysisSummary | "Risk **\(.overallRiskLevel)** ? \(.breakingChangeCount) breaking changes ? \(.governanceIssueCount) governance findings ? \(.endpointImpactCount) potentially affected endpoints")' \
  "$out/result.json" >> "$GITHUB_STEP_SUMMARY"
