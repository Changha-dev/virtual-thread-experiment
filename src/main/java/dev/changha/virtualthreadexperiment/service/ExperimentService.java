package dev.changha.virtualthreadexperiment.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.stream.IntStream;

import dev.changha.virtualthreadexperiment.dto.ExperimentResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class ExperimentService {

    private final ExecutorService platformExecutor;
    private final ExecutorService virtualExecutor;

    public ExperimentService(@Qualifier("platformExecutor") ExecutorService platformExecutor,
                             @Qualifier("virtualExecutor") ExecutorService virtualExecutor) {
        this.platformExecutor = platformExecutor;
        this.virtualExecutor = virtualExecutor;
    }

    public ExperimentResponse run(ExecutionMode mode, int taskCount, long sleepMillis) {
        ExecutorService executor = mode == ExecutionMode.VIRTUAL ? virtualExecutor : platformExecutor;

        long startNanos = System.nanoTime();
        List<CompletableFuture<TaskSnapshot>> futures = IntStream.range(0, taskCount)
            .mapToObj(i -> CompletableFuture.supplyAsync(() -> runSingleTask(sleepMillis), executor))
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
            mode.name(),
            taskCount,
            sleepMillis,
            elapsedMillis,
            throughputPerSecond,
            virtualThreadCount,
            platformThreadCount,
            sampleThreads
        );
    }

    private TaskSnapshot runSingleTask(long sleepMillis) {
        Thread thread = Thread.currentThread();

        try {
            Thread.sleep(sleepMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Task interrupted", e);
        }

        return new TaskSnapshot(thread.getName(), thread.isVirtual());
    }

    private record TaskSnapshot(String threadName, boolean virtual) {
    }
}
