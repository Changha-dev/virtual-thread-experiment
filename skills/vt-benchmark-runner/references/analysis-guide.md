# Analysis Guide

## 1. Check basic quality

- Remove rows with `http_elapsed_ms=NA`.
- Confirm each `tasks/sleep_millis/mode` group has the same round count.
- Flag cases where one mode has missing rounds.

## 2. Compute robust aggregates

Use median as primary metric and p95 as tail metric.

Example (Python/pandas):

```python
import pandas as pd

df = pd.read_csv("benchmark-results/run-01/summary.csv")
df = df[df["http_elapsed_ms"] != "NA"].copy()
df["http_elapsed_ms"] = df["http_elapsed_ms"].astype(float)

agg = (
    df.groupby(["tasks", "sleep_millis", "mode"])["http_elapsed_ms"]
      .agg(median="median", p95=lambda s: s.quantile(0.95), mean="mean", std="std")
      .reset_index()
)
print(agg)
```

## 3. Validate fairness

- Randomize mode order in future experiments.
- Add warm-up rounds and exclude them from final stats.
- Keep CPU governor, JVM options, and machine load stable.

## 4. Keep reproducibility

- Store raw JSON per request.
- Save exact environment values (`TASKS_CSV`, `SLEEPS_CSV`, `ROUNDS`, commit SHA).
