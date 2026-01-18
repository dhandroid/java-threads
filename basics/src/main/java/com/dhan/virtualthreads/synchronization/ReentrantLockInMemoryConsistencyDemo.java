package com.dhan.virtualthreads.synchronization;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Demonstrates how ReentrantLock ensures correctness for shared in-memory state
 * when accessed concurrently by both platform threads and virtual threads.
 */
public class ReentrantLockInMemoryConsistencyDemo {
    private static final Logger logger = LoggerFactory.getLogger(ReentrantLockInMemoryConsistencyDemo.class);

    private static final List<Integer> dataStore = new ArrayList<>();
    private static final Lock lock = new ReentrantLock(true);

    private static final int THREAD_COUNT = 50;
    private static final int WRITES_PER_THREAD = 200;
    private static final int EXPECTED_SIZE = THREAD_COUNT * WRITES_PER_THREAD; // 10,000

    private static void writeToSharedMemory() {
        lock.lock();
        try {
            dataStore.add(dataStore.size());
        } finally {
            lock.unlock();
        }
    }

    private static void runDemo(Thread.Builder builder) throws InterruptedException {
        dataStore.clear();
        CountDownLatch latch = new CountDownLatch(THREAD_COUNT);

        logger.info("Starting {} threads, {} writes each (expected total: {})",
                THREAD_COUNT, WRITES_PER_THREAD, EXPECTED_SIZE);

        for (int i = 0; i < THREAD_COUNT; i++) {
            int threadId = i;
            builder.start(() -> {
                try {
                    for (int j = 0; j < WRITES_PER_THREAD; j++) {
                        writeToSharedMemory();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        Thread.sleep(100);
        logger.info("Final list size: {} (expected: {})", dataStore.size(), EXPECTED_SIZE);
    }

    public static void main(String[] args) throws InterruptedException {
        logger.info("=== ReentrantLock In-Memory Consistency Demo ===");

        logger.info("\n--- Platform Threads ---");
        runDemo(Thread.ofPlatform().name("platform-", 1));

        logger.info("\n--- Virtual Threads ---");
        runDemo(Thread.ofVirtual().name("virtual-", 1));

        logger.info("\n=== Demo Complete ===");
    }
}

