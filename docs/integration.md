# Running APIGuard in automation

## Docker

Build from the repository root. The image build runs the Java tests. These examples use a POSIX shell on Linux, macOS or WSL.

~~~sh
docker build -f backend/Dockerfile -t apiguard:local .
docker run --rm --network none -v "$PWD/backend/specs:/in:ro" apiguard:local analyze --old /in/pass-old.yaml --new /in/pass-new.yaml
~~~

Once the image exists, a consumer only needs the image and two input files. Place `old.yaml` and `new.yaml` in a dedicated `specs` directory. Use a fresh output directory. Map the current user's UID and GID on Linux so the report can be written without granting everyone write access.

~~~bash
set -euo pipefail
out=$(mktemp -d)
run=(docker run --rm --network none --read-only --tmpfs /tmp:size=128m --memory 1g --cpus 2
     --pids-limit 256 --cap-drop ALL --security-opt no-new-privileges
     --user "$(id -u):$(id -g)" -e HOME=/tmp -v "$out:/out")
code=0
"${run[@]}" -v "$PWD/specs:/in:ro" apiguard:local analyze --old /in/old.yaml --new /in/new.yaml --save-json /out/result.json || code=$?
[[ $code == 0 || $code == 1 ]] || exit "$code"
"${run[@]}" apiguard:local report --json /out/result.json --output /out/report.html
echo "Report saved in $out"
exit "$code"
~~~

Use a job timeout and dedicated, read-only input mounts. The report process needs no access to the input files unless you choose to include source. The image defaults to a non-root user. Running it without `analyze` or `report` starts the HTTP server. Bind any published port to loopback and use trusted local inputs.

## GitHub Actions

Under **Actions ? API Change Analysis ? Run workflow**, choose a revision and two checked-in contract paths. The e-commerce defaults deliberately fail the gate. For a green run, set the paths to `backend/specs/pass-old.yaml` and `backend/specs/pass-new.yaml`.

The job validates paths, isolates the inputs, compares the CLI status with the structured decision and uploads `report.html` and `result.json` for seven days before enforcing the gate. No artifact is promised for execution errors. Download and extract the report locally. Findings can reveal schema and operation names.

**Verify APIGuard** runs regression checks separately. It expects the negative fixture to be blocked, so a correct negative test succeeds. It runs without package-write permission and never publishes an image.

## Another repository

Build the image from an approved APIGuard commit in trusted CI. Store it in your own registry and record its immutable digest. Set the consumer repository variable `APIGUARD_IMAGE` to that digest-qualified reference. Use a trusted runner with read access to the image. For a private registry, grant pull-only access separately. Do not expose registry credentials to untrusted pull requests.

~~~yaml
name: Contract check
on: pull_request
permissions:
  contents: read
jobs:
  compare:
    runs-on: ubuntu-latest
    timeout-minutes: 10
    steps:
      - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1
        with:
          persist-credentials: false
          fetch-depth: 0
      - name: Compare the base and proposed contract
        env:
          BASE: ${{ github.event.pull_request.base.sha }}
          IMAGE: ${{ vars.APIGUARD_IMAGE }}
        run: |
          set -euo pipefail
          [[ "$IMAGE" =~ @sha256:[0-9a-f]{64}$ ]]
          inputs=$(mktemp -d)
          git show "$BASE:specs/api.yaml" > "$inputs/old.yaml"
          git show HEAD:specs/api.yaml > "$inputs/new.yaml"
          docker run --rm --network none --memory 1g --cpus 2 --pids-limit 256 \
            -v "$inputs:/in:ro" "$IMAGE" analyze --old /in/old.yaml --new /in/new.yaml
~~~

Change both `specs/api.yaml` paths to the consumer's contract. This example checks a contract present on both revisions. Use the two-command Docker example above to preserve HTML artifacts on a failed comparison.
