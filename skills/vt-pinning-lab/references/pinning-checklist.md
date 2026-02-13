# Pinning Checklist

## 1. Build two equivalent paths

- Path A: `synchronized` critical section.
- Path B: `ReentrantLock` critical section.
- Keep everything else identical.

## 2. Intentionally create pinning pressure

Inside critical section, include blocking work such as:

- `Thread.sleep(...)`
- blocking I/O
- long JNI/native call (if available)

## 3. Collect observability signals

- JFR event: `jdk.VirtualThreadPinned`
- API latency: median and p95
- Error rate and timeout rate
- Thread dump sample for qualitative confirmation

## 4. Compare with controlled inputs

Hold the following constant between A/B runs:

- JVM flags
- task matrix
- machine load
- warm-up policy

## 5. Decision rule

Treat `ReentrantLock` as improvement only when:

- pinned-event count decreases materially, and
- p95 latency does not regress, and
- correctness remains unchanged.
