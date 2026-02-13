---
name: vt-pinning-lab
description: Build and validate virtual-thread pinning scenarios, compare synchronized and ReentrantLock behavior, and verify improvements with JFR pinned-thread events. Use when investigating carrier-thread pinning risks and lock strategy changes.
---

# VT Pinning Lab

## Overview

Reproduce pinning behavior in a controlled way.
Measure pinning before and after lock strategy changes.

## Workflow

1. Implement a baseline `synchronized` scenario with blocking work in the critical section.
2. Implement a `ReentrantLock` variant with equivalent semantics.
3. Drive both scenarios under the same load matrix.
4. Capture JFR and extract `jdk.VirtualThreadPinned` events.
5. Compare event count and end-to-end latency.

## Scenario Requirements

- Keep business logic equivalent across lock strategies.
- Use the same endpoint parameters for both paths.
- Include `tasks`, `holdMillis`, and `rounds`.
- Report errors and timeouts explicitly.

## Verification Target

Do not conclude from throughput only.
Confirm whether pinned-event count falls and whether tail latency improves.

## Reference

Load `references/pinning-checklist.md` before implementing or analyzing results.
Use `scripts/summarize_pinned_events.sh` to inspect a JFR file quickly.
