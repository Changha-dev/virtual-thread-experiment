package dev.changha.virtualthreadexperiment.dto;

import java.util.List;

public record ExperimentResponse(
    String mode,
    int taskCount,
    long taskSleepMillis,
    long totalElapsedMillis,
    double throughputPerSecond,
    long virtualThreadCount,
    long platformThreadCount,
    List<String> sampleThreads
) {
}
