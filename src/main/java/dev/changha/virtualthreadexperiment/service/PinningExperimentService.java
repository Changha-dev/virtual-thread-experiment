package dev.changha.virtualthreadexperiment.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

import dev.changha.virtualthreadexperiment.dto.ExperimentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class PinningExperimentService {

    private static final Logger log = LoggerFactory.getLogger(PinningExperimentService.class);
    private static final int DEBUG_SAMPLE_LIMIT = 20;

    private final ExecutorService platformExecutor;
    private final ExecutorService virtualExecutor;

    private final Object monitor = new Object();
    private final ReentrantLock reentrantLock = new ReentrantLock();

    public PinningExperimentService(@Qualifier("platformExecutor") ExecutorService platformExecutor,
                                    @Qualifier("virtualExecutor") ExecutorService virtualExecutor) {
        this.platformExecutor = platformExecutor;
        this.virtualExecutor = virtualExecutor;
    }

    public ExperimentResponse runSynchronized(ExecutionMode mode, int taskCount, long ioBlockMillis) {
        return run("PINNING_SYNCHRONIZED", LockStrategy.SYNCHRONIZED, mode, taskCount, ioBlockMillis);
    }

    public ExperimentResponse runReentrantLock(ExecutionMode mode, int taskCount, long ioBlockMillis) {
        return run("PINNING_REENTRANT_LOCK", LockStrategy.REENTRANT_LOCK, mode, taskCount, ioBlockMillis);
    }

    private ExperimentResponse run(String experimentName,
                                   LockStrategy lockStrategy,
                                   ExecutionMode mode,
                                   int taskCount,
                                   long ioBlockMillis) {
        ExecutorService executor = mode == ExecutionMode.VIRTUAL ? virtualExecutor : platformExecutor;
        AtomicInteger debugCounter = new AtomicInteger(0);

        long startNanos = System.nanoTime();
        List<CompletableFuture<TaskSnapshot>> futures = IntStream.range(0, taskCount)
            .mapToObj(i -> CompletableFuture.supplyAsync(
                () -> runSingleTask(lockStrategy, ioBlockMillis, debugCounter), executor))
            .toList();
        List<TaskSnapshot> snapshots = futures.stream()
            .map(CompletableFuture::join)
            .toList();
        long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000;

        long virtualThreadCount = snapshots.stream().filter(TaskSnapshot::virtual).count();
        long platformThreadCount = taskCount - virtualThreadCount;
        double throughputPerSecond = elapsedMillis == 0
            ? taskCount
            : taskCount / (elapsedMillis / 1000.0);
        List<String> sampleThreads = snapshots.stream()
            .map(TaskSnapshot::threadName)
            .distinct()
            .limit(10)
            .toList();

        return new ExperimentResponse(
            mode.name() + "_" + experimentName,
            taskCount,
            ioBlockMillis,
            elapsedMillis,
            throughputPerSecond,
            virtualThreadCount,
            platformThreadCount,
            sampleThreads
        );
    }

    private TaskSnapshot runSingleTask(LockStrategy lockStrategy,
                                       long ioBlockMillis,
                                       AtomicInteger debugCounter) {
        Thread thread = Thread.currentThread();

        if (lockStrategy == LockStrategy.SYNCHRONIZED) {
            synchronized (monitor) {
                logSample(lockStrategy, "enter", ioBlockMillis, thread, debugCounter);
                simulateBlockingIo(ioBlockMillis);
                logSample(lockStrategy, "exit", ioBlockMillis, thread, debugCounter);
            }
        } else {
            reentrantLock.lock();
            try {
                logSample(lockStrategy, "enter", ioBlockMillis, thread, debugCounter);
                simulateBlockingIo(ioBlockMillis);
                logSample(lockStrategy, "exit", ioBlockMillis, thread, debugCounter);
            } finally {
                reentrantLock.unlock();
            }
        }

        return new TaskSnapshot(thread.getName(), thread.isVirtual());
    }

    private void simulateBlockingIo(long ioBlockMillis) {
        try {
            Thread.sleep(ioBlockMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Pinning simulation interrupted", e);
        }
    }

    private void logSample(LockStrategy lockStrategy,
                           String phase,
                           long ioBlockMillis,
                           Thread thread,
                           AtomicInteger debugCounter) {
        if (!log.isDebugEnabled()) {
            return;
        }

        int idx = debugCounter.getAndIncrement();
        if (idx >= DEBUG_SAMPLE_LIMIT) {
            return;
        }

        boolean pinningCandidate = lockStrategy == LockStrategy.SYNCHRONIZED && thread.isVirtual();
        log.debug(
            "pinning-lab phase={}, strategy={}, thread={}, virtual={}, ioBlockMillis={}, pinningCandidate={}",
            phase,
            lockStrategy,
            thread.getName(),
            thread.isVirtual(),
            ioBlockMillis,
            pinningCandidate
        );
    }

    private record TaskSnapshot(String threadName, boolean virtual) {
    }

    private enum LockStrategy {
        SYNCHRONIZED,
        REENTRANT_LOCK
    }
}
