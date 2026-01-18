package com.dhan.virtualthreads.carrierthreadsdemo;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Task {
    private static final Logger logger =
            LoggerFactory.getLogger(Task.class);

    public static void ioTask(int taskId) {
        try {
            logger.info(
                "START taskId={} | currentThread={}",
                taskId,
                Thread.currentThread()
            );

            Thread.sleep(Duration.ofSeconds(10));

            logger.info(
                "END   taskId={} | currentThread={}",
                taskId,
                Thread.currentThread()
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

