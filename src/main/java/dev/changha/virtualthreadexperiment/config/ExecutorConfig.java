package dev.changha.virtualthreadexperiment.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExecutorConfig {

    @Bean(name = "platformExecutor", destroyMethod = "close")
    public ExecutorService platformExecutor(@Value("${experiment.platform-thread-pool-size:100}") int poolSize) {
        return Executors.newFixedThreadPool(poolSize, Thread.ofPlatform().name("platform-worker-", 0).factory());
    }

    @Bean(name = "virtualExecutor", destroyMethod = "close")
    public ExecutorService virtualExecutor() {
        return Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("virtual-worker-", 0).factory());
    }
}
