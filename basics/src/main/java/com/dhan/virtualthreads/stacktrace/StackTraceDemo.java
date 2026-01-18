package com.dhan.virtualthreads.stacktrace;

import java.util.concurrent.CountDownLatch;

public class StackTraceDemo {

    private static final int TASK_COUNT = 20;

    public static void main(String[] args) throws InterruptedException {

        // Switch builders to compare behavior

        // Platform threads
        // var builder = Thread.ofPlatform().name("platform-", 1);

        // Virtual threads
        var builder = Thread.ofVirtual().name("virtual-", 1);

        CountDownLatch latch = new CountDownLatch(TASK_COUNT);

        for (int i = 1; i <= TASK_COUNT; i++) {
            int taskId = i;
            builder.start(() -> {
                try {
                    Task.execute(taskId);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
    }
}

