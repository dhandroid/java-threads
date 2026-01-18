package com.dhan.virtualthreads.carrierthreadsdemo;

import java.util.concurrent.CountDownLatch;

public class CarrierThreadObservationDemo {

    private static final int TASK_COUNT = 20;

    public static void main(String[] args)
            throws InterruptedException {

        CountDownLatch latch =
                new CountDownLatch(TASK_COUNT);

        var builder = Thread.ofVirtual()
                .name("virtual-", 1);

        for (int i = 0; i < TASK_COUNT; i++) {
            int taskId = i;
            builder.start(() -> {
                try {
                    Task.ioTask(taskId);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
    }
}

