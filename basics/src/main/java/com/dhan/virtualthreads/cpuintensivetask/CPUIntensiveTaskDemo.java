package com.dhan.virtualthreads.cpuintensivetask;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;

public class CPUIntensiveTaskDemo {
    private static final Logger logger = LoggerFactory.getLogger(CPUIntensiveTaskDemo.class);
    private static final int FIBONACCI_N = 45;
    private static final int WARMUP_RUNS = 3;

    public static void main(String[] args) throws InterruptedException {
        int processors = Runtime.getRuntime().availableProcessors();
        logger.info("Available processors: {}", processors);

        // Warm up JVM
        logger.info("=== Warming up JVM ===");
        for (int i = 0; i < WARMUP_RUNS; i++) {
            logger.info("Warmup run {} of {}", i + 1, WARMUP_RUNS);
            runDemo(Thread.ofVirtual().name("warmup-virtual-", 1), 10);
        }
        logger.info("=== Warmup complete ===\n");

        // Test with different task counts
        int[] taskCounts = {processors, 2 * processors, 3 * processors};

        for (int taskCount : taskCounts) {
            logger.info("========================================");
            logger.info("Testing with {} tasks", taskCount);
            logger.info("========================================\n");

            // Test Platform Threads
            logger.info("--- Platform Threads ---");
            long platformTime = runDemo(
                    Thread.ofPlatform().name("platform-", 1),
                    taskCount
            );
            logger.info("Platform threads total time: {}ms\n", platformTime);

            // Test Virtual Threads
            logger.info("--- Virtual Threads ---");
            long virtualTime = runDemo(
                    Thread.ofVirtual().name("virtual-", 1),
                    taskCount
            );
            logger.info("Virtual threads total time: {}ms\n", virtualTime);

            // Comparison
            logger.info("--- Comparison ---");
            logger.info("Platform: {}ms | Virtual: {}ms", platformTime, virtualTime);
            if (platformTime < virtualTime) {
                double ratio = (double) virtualTime / platformTime;
                logger.info("Platform threads were {}x faster", String.format("%.2f", ratio));
            } else {
                double ratio = (double) platformTime / virtualTime;
                logger.info("Virtual threads were {}x faster", String.format("%.2f", ratio));
            }
            logger.info("========================================\n\n");
        }
    }

    public static long runDemo(Thread.Builder builder, int taskCount) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(taskCount);
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < taskCount; i++) {
            int taskId = i;
            builder.start(() -> {
                try {
                    Task.cpuIntensiveTask(FIBONACCI_N);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }
}

