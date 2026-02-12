package dev.changha.virtualthreadexperiment.dto;

public record CompareResponse(
    ExperimentResponse platform,
    ExperimentResponse virtual,
    double speedupRatio
) {
}
