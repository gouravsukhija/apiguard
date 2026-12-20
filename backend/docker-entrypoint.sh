#!/bin/sh
set -e
if [ "$1" = "report" ]; then
  shift
  cd /report
  exec node node_modules/.bin/tsx --tsconfig scripts/tsconfig.json scripts/generate-report.tsx "$@"
else
  exec java -jar /app/apiguard.jar "$@"
fi
