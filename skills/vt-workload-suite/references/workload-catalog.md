# Workload Catalog

## IO-Bound Template

Use one of:

- `Thread.sleep(...)` for simple blocking simulation.
- Blocking HTTP call to a controlled endpoint.
- Blocking file read/write with fixed-size payload.

Recommended parameters:

- `tasks`: 1k, 5k, 10k
- `sleepMillis` or I/O latency target: 5, 20, 100
- rounds: at least 7

## CPU-Bound Template

Use deterministic compute:

- Hash loop (`SHA-256`) with fixed input size
- Prime search up to `N`
- Matrix multiply with fixed dimensions

Recommended parameters:

- `tasks`: 100, 500, 1000
- `iterations`: low/mid/high tiers (for example 10k/100k/1m)
- rounds: at least 7

## Mixed Template

Run short compute, then blocking I/O in each task.

Use this to model API handlers that parse data and call remote services.

## Anti-Patterns

- Compare two modes with different payload sizes.
- Run only one round and treat result as conclusion.
- Change JVM flags between runs without recording them.
- Run benchmarks under high background load without noting it.
