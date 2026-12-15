#!/bin/bash
# Runs the citation accuracy test several times and prints the result of each run and the average.
# The app must be running and the MARP PDFs must be indexed.
#
#   ./accuracy-average.sh       10 runs
#   ./accuracy-average.sh 3     3 runs

cd "$(dirname "$0")/frontend" || exit 1

runs=${1:-10}
if ! [[ "$runs" =~ ^[1-9][0-9]*$ ]]; then
  echo "Usage: $0 [number of runs]"
  exit 1
fi

correct=0
total=0
failed=""

for ((i = 1; i <= runs; i++)); do
  output=$(env -u CI npx playwright test accuracy 2>&1)
  # The line looks like: Citation accuracy: 14/15 = 93%
  result=$(echo "$output" | grep -m1 -oE '^Citation accuracy: [0-9]+/[0-9]+ = [0-9]+%')

  if [ -z "$result" ]; then
    echo "Run $i gave no result:"
    echo "$output" | tail -20
    exit 1
  fi

  echo "Run $i: ${result#Citation accuracy: }"
  score=$(echo "$result" | grep -oE '[0-9]+/[0-9]+')
  correct=$((correct + ${score%/*}))
  total=$((total + ${score#*/}))
  failed+=$(echo "$output" | grep '^FAIL' | sed 's/^FAIL *//')$'\n'
done

echo
awk -v c="$correct" -v t="$total" 'BEGIN { printf "Average: %d/%d = %.1f%%\n", c, t, 100 * c / t }'

if [ -n "${failed//$'\n'/}" ]; then
  echo
  echo "Failed questions (number of runs):"
  echo "$failed" | grep . | sort | uniq -c | sort -rn
fi
