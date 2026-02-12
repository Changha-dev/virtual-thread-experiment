package dev.changha.virtualthreadexperiment.controller;

import dev.changha.virtualthreadexperiment.dto.CompareResponse;
import dev.changha.virtualthreadexperiment.dto.ExperimentResponse;
import dev.changha.virtualthreadexperiment.dto.RequestThreadResponse;
import dev.changha.virtualthreadexperiment.service.ExecutionMode;
import dev.changha.virtualthreadexperiment.service.ExperimentService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/experiments")
public class ExperimentController {

    private final ExperimentService experimentService;

    public ExperimentController(ExperimentService experimentService) {
        this.experimentService = experimentService;
    }

    @GetMapping("/platform")
    public ExperimentResponse runPlatform(
        @RequestParam(defaultValue = "1000") @Min(1) @Max(200000) int tasks,
        @RequestParam(defaultValue = "100") @Min(1) @Max(60000) long sleepMillis
    ) {
        return experimentService.run(ExecutionMode.PLATFORM, tasks, sleepMillis);
    }

    @GetMapping("/virtual")
    public ExperimentResponse runVirtual(
        @RequestParam(defaultValue = "1000") @Min(1) @Max(200000) int tasks,
        @RequestParam(defaultValue = "100") @Min(1) @Max(60000) long sleepMillis
    ) {
        return experimentService.run(ExecutionMode.VIRTUAL, tasks, sleepMillis);
    }

    @GetMapping("/compare")
    public CompareResponse runCompare(
        @RequestParam(defaultValue = "1000") @Min(1) @Max(200000) int tasks,
        @RequestParam(defaultValue = "100") @Min(1) @Max(60000) long sleepMillis
    ) {
        ExperimentResponse platform = experimentService.run(ExecutionMode.PLATFORM, tasks, sleepMillis);
        ExperimentResponse virtual = experimentService.run(ExecutionMode.VIRTUAL, tasks, sleepMillis);

        double speedupRatio = virtual.totalElapsedMillis() == 0
            ? 0.0
            : platform.totalElapsedMillis() / (double) virtual.totalElapsedMillis();

        return new CompareResponse(platform, virtual, speedupRatio);
    }

    @GetMapping("/request-thread")
    public RequestThreadResponse runOnRequestThread(
        @RequestParam(defaultValue = "100") @Min(1) @Max(60000) long sleepMillis
    ) throws InterruptedException {
        Thread.sleep(sleepMillis);

        Thread currentThread = Thread.currentThread();
        return new RequestThreadResponse(currentThread.getName(), currentThread.isVirtual());
    }
}
