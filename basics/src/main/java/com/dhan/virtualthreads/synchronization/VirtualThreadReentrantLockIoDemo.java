package com.dhan.virtualthreads.synchronization;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Demonstrates how ReentrantLock avoids virtual-thread pinning in Java 21–23
 * when performing I/O inside a critical section.
 *
 * Unlike synchronized, ReentrantLock allows virtual threads to unmount while
 * waiting for the lock, so fetch tasks do not starve.
 */
public class VirtualThreadReentrantLockIoDemo {
    private static final Logger logger = LoggerFactory.getLogger(VirtualThreadReentrantLockIoDemo.class);

    private static final Lock documentLock = new ReentrantLock(true);

    private static final int UPDATE_THREADS = 50;
    private static final int FETCH_THREADS = 3;
    private static final int OBSERVE_SECONDS = 15;

    private static void updateSharedDocument() {
        logger.info("UPDATE STARTED | thread={}", Thread.currentThread());
        documentLock.lock();
        try {
            Thread.sleep(Duration.ofSeconds(10));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("UPDATE interrupted");
        } finally {
            documentLock.unlock();
        }
        logger.info("UPDATE ENDED   | thread={}", Thread.currentThread());
    }

    private static void fetchUserProfile() {
        logger.info("FETCH STARTED  | thread={}", Thread.currentThread());
        try {
            Thread.sleep(Duration.ofSeconds(1));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("FETCH interrupted");
        }
        logger.info("FETCH ENDED    | thread={}", Thread.currentThread());
    }

    private static void runDemo(Thread.Builder builder) {
        for (int i = 0; i < UPDATE_THREADS; i++) {
            builder.start(() -> updateSharedDocument());
        }
        for (int i = 0; i < FETCH_THREADS; i++) {
            builder.start(() -> fetchUserProfile());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        String javaVersion = System.getProperty("java.version");
        int processors = Runtime.getRuntime().availableProcessors();

        logger.info("=== Virtual Thread ReentrantLock I/O Demo ===");
        logger.info("Java version: {} | Available processors: {}", javaVersion, processors);
        logger.info("Using ReentrantLock (no synchronized) to avoid virtual-thread pinning");
        logger.info("UPDATE: {} threads, 10s each (sequential under lock) | FETCH: {} threads, 1s each",
                UPDATE_THREADS, FETCH_THREADS);

        runDemo(Thread.ofVirtual().name("virtual-", 1));

        logger.info("Keeping JVM alive for {} seconds to observe...", OBSERVE_SECONDS);
        Thread.sleep(OBSERVE_SECONDS * 1000L);

        logger.info("=== Demo Complete ===");
        logger.info("Fetch tasks complete without starvation; update tasks run sequentially.");
    }
}

