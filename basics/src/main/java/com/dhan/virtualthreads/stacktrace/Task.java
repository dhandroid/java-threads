package com.dhan.virtualthreads.stacktrace;

import com.dhan.virtualthreads.stacktrace.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class Task {

    private static final Logger logger =
            LoggerFactory.getLogger(Task.class);

    public static void execute(int i) {
        logger.info("START task {}", i);
        try {
            method1(i);
        } catch (Exception e) {
            logger.error("ERROR for task {}", i, e);
        }
        logger.info("END task {}", i);
    }

    private static void method1(int i) {
        CommonUtils.sleep(Duration.ofMillis(300));
        try {
            method2(i);
        } catch (Exception e) {
            throw new RuntimeException("Wrapped exception", e);
        }
    }

    private static void method2(int i) {
        CommonUtils.sleep(Duration.ofMillis(200));
        method3(i);
    }

    private static void method3(int i) {
        CommonUtils.sleep(Duration.ofMillis(100));
        if (i == 4) {
            throw new IllegalArgumentException("I cannot be four");
        }
    }
}

