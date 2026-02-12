package dev.changha.virtualthreadexperiment.dto;

public record RequestThreadResponse(
    String threadName,
    boolean virtual
) {
}
