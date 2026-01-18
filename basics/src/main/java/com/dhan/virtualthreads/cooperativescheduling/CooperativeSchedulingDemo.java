package com.dhan.virtualthreads.cooperativescheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CooperativeSchedulingDemo {
    private static final Logger logger = LoggerFactory.getLogger(CooperativeSchedulingDemo.class);

    static {
        // Configure virtual thread scheduler to use only 1 carrier thread
        System.setProperty("jdk.virtualThreadScheduler.parallelism", "1");
        System.setProperty("jdk.virtualThreadScheduler.maxPoolSize", "1");
        logger.info("Virtual thread scheduler configured: parallelism=1, maxPoolSize=1");
    }

    private static void demo(int threadNumber) {
        logger.info("Thread {} STARTED", threadNumber);
        
        for (int i = 0; i < 10; i++) {
            logger.info("Thread {} | Loop {} | currentThread={}", 
                    threadNumber, i, Thread.currentThread());
            
            // Cooperative scheduling rules
            if (threadNumber == 1 && i % 2 == 0) {
                // Thread 1 yields on even numbers
                Thread.yield();
                logger.debug("Thread {} yielded at loop {}", threadNumber, i);
            } else if (threadNumber == 2) {
                // Thread 2 always yields
                Thread.yield();
                logger.debug("Thread {} yielded at loop {}", threadNumber, i);
            }
            // Thread 3 never yields
        }
        
        logger.info("Thread {} ENDED", threadNumber);
    }

    public static void main(String[] args) throws InterruptedException {
        logger.info("=== Cooperative Scheduling Demo ===");
        logger.info("Starting 3 virtual threads with 1 carrier thread\n");

        Thread.Builder builder = Thread.ofVirtual()
                .name("cooperative-", 1);

        // Start three virtual threads
        builder.start(() -> demo(1));
        builder.start(() -> demo(2));
        builder.start(() -> demo(3));

        // Prevent JVM exit by sleeping main thread
        logger.info("Main thread sleeping for 3 seconds...");
        Thread.sleep(3000);
        logger.info("Main thread finished");
    }
}

