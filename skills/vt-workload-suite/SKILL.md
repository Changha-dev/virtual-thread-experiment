---
name: vt-workload-suite
description: Design and implement workload scenarios for virtual-thread experiments, including IO-bound, CPU-bound, and mixed workloads with tunable parameters. Use when extending benchmark coverage beyond simple sleep-based tasks.
---

# VT Workload Suite

## Overview

Define workload scenarios that reflect real system behavior.
Keep each scenario parameterized and independently runnable.

## Workflow

1. Choose workload class: IO-bound, CPU-bound, or mixed.
2. Implement one endpoint per workload with shared response schema.
3. Expose control parameters (`tasks`, `iterations`, `payloadSize`, `sleepMillis`).
4. Run both executors against the same matrix.
5. Record median/p95 and resource usage.

## Required Design Rules

- Separate workload logic from executor selection.
- Keep workload deterministic for the same input parameters.
- Avoid hidden shared state that can distort comparisons.
- Return enough metadata to reproduce a run.

## Minimum Scenario Set

- IO-bound: simulated or real blocking I/O.
- CPU-bound: pure compute loop with configurable iterations.
- Mixed: compute plus blocking call in one task.

## Reference

Read `references/workload-catalog.md` for templates, parameter ranges, and anti-patterns.
