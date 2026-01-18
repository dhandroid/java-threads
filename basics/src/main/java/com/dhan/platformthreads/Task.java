package com.dhan.platformthreads;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Task {
    private static final Logger logger = LoggerFactory.getLogger(Task.class);

    public static void ioIntensiveTask(int i) {
        logger.info("Task {} started", i);
        try {
            Thread.sleep(Duration.ofSeconds(10));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Task {} interrupted", i, e);
        } finally {
            logger.info("Task {} ended", i);
        }
    }
}

