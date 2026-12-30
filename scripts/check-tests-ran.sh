#!/usr/bin/env bash
# Fails if any test class of a service did not run, so tests cannot be skipped silently.
# Run after "mvn verify". Usage: scripts/check-tests-ran.sh <service>
set -euo pipefail

service="${1:?usage: $0 <service>}"
source_dir="$service/src/test/java"
summary="${GITHUB_STEP_SUMMARY:-/dev/null}"
missing=0
total=0

printf '### Tests: %s\n\n| Test class | Tests run |\n|---|---|\n' "$service" >>"$summary"
while IFS= read -r file; do
  class="${file#"$source_dir"/}"
  class="${class%.java}"
  class="${class//\//.}"
  report="$service/target/surefire-reports/TEST-$class.xml"
  ran=0
  if [ -f "$report" ]; then
    suite=$(tr '\n' ' ' <"$report" | grep -oE '<testsuite [^>]*>' | head -1)
    tests=$(sed -E 's/.* tests="([0-9]+)".*/\1/' <<<"$suite")
    skipped=$(sed -E 's/.* skipped="([0-9]+)".*/\1/' <<<"$suite")
    ran=$((tests - skipped))
  fi
  echo "$class: $ran tests run"
  echo "| $class | $ran |" >>"$summary"
  total=$((total + ran))
  if [ "$ran" -eq 0 ]; then
    echo "::error file=$file::No tests ran in $class"
    missing=$((missing + 1))
  fi
done < <(find "$source_dir" -name '*Test.java' -o -name '*Tests.java' | sort)

echo "$service: $total tests run"
[ "$total" -gt 0 ] && [ "$missing" -eq 0 ]
