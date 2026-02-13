---
name: vt-benchmark-runner
description: Run repeatable benchmark matrices for virtual-thread vs platform-thread experiments, save raw API responses, and produce a summary CSV for statistical analysis. Use when comparing throughput/latency across tasks, sleep times, and rounds.
---

# VT Benchmark Runner

## Overview

Run benchmark matrices with fixed inputs and repeated rounds.
Save raw JSON responses and a flat summary table to avoid one-off measurements.

## Workflow

1. Start the target app locally.
2. Set matrix inputs with environment variables.
3. Run `scripts/run_benchmark_matrix.sh`.
4. Analyze `summary.csv` and raw JSON files.
5. Report median/p95 across rounds, not a single run.

## Run Matrix

Use:

```bash
BASE_URL=http://localhost:8080 \
TASKS_CSV=1000,5000,10000 \
SLEEPS_CSV=10,100 \
ROUNDS=7 \
OUT_DIR=benchmark-results/run-01 \
bash skills/vt-benchmark-runner/scripts/run_benchmark_matrix.sh
```

## Inputs

- `BASE_URL`: target server base URL.
- `TASKS_CSV`: comma-separated task counts.
- `SLEEPS_CSV`: comma-separated sleep times in milliseconds.
- `ROUNDS`: repeat count for each task/sleep pair.
- `OUT_DIR`: output directory.

## Outputs

- `summary.csv`: one row per request call.
- `raw/*.json`: raw API payloads for reproducible post-analysis.
- `raw/*-error.txt`: failed request logs.

## Analysis

Load `references/analysis-guide.md` when computing medians, p95, and fairness checks.
