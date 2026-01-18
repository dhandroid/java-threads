package com.dhan.virtualthreads.stacktrace.util;

import java.time.Duration;

public class CommonUtils {

    public static void sleep(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

