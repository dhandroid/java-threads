package com.dhan.virtualthreads;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Task {
    private static final Logger logger = LoggerFactory.getLogger(Task.class);

    public static void ioIntensiveTask(int taskId) {
        logger.info("Task {} started", taskId);
        try {
            Thread.sleep(Duration.ofSeconds(60));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Task {} interrupted", taskId, e);
        } finally {
            logger.info("Task {} ended", taskId);
        }
    }
}

