package com.dhan.platformthreads;

public class InboundOutboundTaskDemo {
    private static final int MAX_PLATFORM_THREADS = 10;

    public static void main(String[] args) {
        platformThreadDemo();
    }

    private static void platformThreadDemo() {
        for (int i = 0; i < MAX_PLATFORM_THREADS; i++) {
            int taskId = i;
            Thread thread = new Thread(() -> Task.ioIntensiveTask(taskId));
            thread.start();
        }
    }
}

