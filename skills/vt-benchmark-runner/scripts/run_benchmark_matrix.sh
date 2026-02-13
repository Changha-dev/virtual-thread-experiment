#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
TASKS_CSV="${TASKS_CSV:-1000,5000,10000}"
SLEEPS_CSV="${SLEEPS_CSV:-10,100}"
ROUNDS="${ROUNDS:-5}"
OUT_DIR="${OUT_DIR:-benchmark-results/$(date +%Y%m%d-%H%M%S)}"

mkdir -p "$OUT_DIR/raw"
SUMMARY_FILE="$OUT_DIR/summary.csv"
printf "round,tasks,sleep_millis,mode,http_elapsed_ms,file\n" > "$SUMMARY_FILE"

split_csv_to_lines() {
  local csv="$1"
  tr ',' '\n' <<<"$csv"
}

for round in $(seq 1 "$ROUNDS"); do
  while IFS= read -r tasks; do
    [ -z "$tasks" ] && continue
    while IFS= read -r sleep_ms; do
      [ -z "$sleep_ms" ] && continue
      for mode in platform virtual compare; do
        url="${BASE_URL}/api/experiments/${mode}?tasks=${tasks}&sleepMillis=${sleep_ms}"
        tmp_body="$(mktemp)"
        raw_file="$OUT_DIR/raw/r${round}-t${tasks}-s${sleep_ms}-${mode}.json"

        if time_total="$(curl -fsS -o "$tmp_body" -w "%{time_total}" "$url")"; then
          elapsed_ms="$(awk -v t="$time_total" 'BEGIN { printf "%.0f", t * 1000 }')"
          mv "$tmp_body" "$raw_file"
          printf "%s,%s,%s,%s,%s,%s\n" \
            "$round" "$tasks" "$sleep_ms" "$mode" "$elapsed_ms" "$raw_file" >> "$SUMMARY_FILE"
        else
          raw_file="$OUT_DIR/raw/r${round}-t${tasks}-s${sleep_ms}-${mode}-error.txt"
          mv "$tmp_body" "$raw_file" 2>/dev/null || true
          printf "request failed: %s\n" "$url" > "$raw_file"
          printf "%s,%s,%s,%s,%s,%s\n" \
            "$round" "$tasks" "$sleep_ms" "$mode" "NA" "$raw_file" >> "$SUMMARY_FILE"
        fi
      done
    done < <(split_csv_to_lines "$SLEEPS_CSV")
  done < <(split_csv_to_lines "$TASKS_CSV")
done

echo "Benchmark finished."
echo "Summary: $SUMMARY_FILE"
