package com.dhan.virtualthreads;

import java.util.concurrent.CountDownLatch;

public class VirtualThreadDemo {
    private static final int MAX_VIRTUAL_THREADS = 100_000;

    public static void main(String[] args) throws InterruptedException {
        virtualThreadDemo();
    }

    private static void virtualThreadDemo() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(MAX_VIRTUAL_THREADS);

        for (int i = 0; i < MAX_VIRTUAL_THREADS; i++) {
            int taskId = i;
            Thread.ofVirtual()
                    .name("virtual-", 1)
                    .start(() -> {
                        try {
                            Task.ioIntensiveTask(taskId);
                        } finally {
                            latch.countDown();
                        }
                    });
        }

        latch.await();
    }
}

