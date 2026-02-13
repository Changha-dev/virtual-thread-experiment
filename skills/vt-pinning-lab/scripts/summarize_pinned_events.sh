#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ]; then
  echo "Usage: $0 <recording.jfr> [output.txt]" >&2
  exit 1
fi

INPUT_JFR="$1"
OUTPUT_FILE="${2:-pinned-events.txt}"

jfr print --events jdk.VirtualThreadPinned "$INPUT_JFR" > "$OUTPUT_FILE"
COUNT="$(grep -c "jdk.VirtualThreadPinned" "$OUTPUT_FILE" || true)"

echo "Pinned event summary written to: $OUTPUT_FILE"
echo "Pinned event count: $COUNT"
