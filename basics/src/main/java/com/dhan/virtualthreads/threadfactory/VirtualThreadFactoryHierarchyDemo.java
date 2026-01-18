package com.dhan.virtualthreads.threadfactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadFactory;

/**
 * Demonstrates WHY ThreadFactory should be used instead of Thread.Builder
 * when multiple threads create child threads concurrently.
 *
 * KEY CONCEPTS:
 * -------------
 * 1. Thread.Builder is NOT thread-safe:
 *    - It holds mutable configuration state
 *    - If multiple threads call builder.start(runnable) concurrently, they can
 *      interfere with each other (e.g., name numbering, platform/daemon flags)
 *    - Use Thread.Builder only from a single thread, or for one-off configuration
 *
 * 2. ThreadFactory IS thread-safe:
 *    - factory.newThread(runnable) creates an independent Thread each time
 *    - Each call is self-contained; no shared mutable state between invocations
 *    - Safe to use from many threads concurrently (e.g., parent threads creating children)
 *
 * 3. ThreadFactory is mandatory when threads create child threads:
 *    - Parents must pass a shared ThreadFactory (or Executor) to create children
 *    - Do NOT share a single Thread.Builder across parent threads
 */
public class VirtualThreadFactoryHierarchyDemo {
    private static final Logger logger = LoggerFactory.getLogger(VirtualThreadFactoryHierarchyDemo.class);

    // Shared ThreadFactory: safe to use from multiple parent threads concurrently.
    // Each parent will call factory.newThread(childRunnable).start()
    private static final ThreadFactory virtualThreadFactory = Thread.ofVirtual()
            .name("vt-worker-", 1)
            .factory();

    private static final int PARENT_COUNT = 3;
    private static final int CHILD_SLEEP_MS = 2000;
    private static final int MAIN_WAIT_MS = 3000;

    public static void main(String[] args) throws InterruptedException {
        logger.info("=== VirtualThreadFactoryHierarchyDemo ===");
        logger.info("Main thread: {}", Thread.currentThread());
        logger.info("Creating {} parent virtual threads; each parent creates 1 child via shared ThreadFactory",
                PARENT_COUNT);
        logger.info("");

        CountDownLatch latch = new CountDownLatch(PARENT_COUNT * 2); // 3 parents + 3 children = 6

        // Main creates 3 parent threads using the same factory.
        // We could use the factory here too; for the initial 3 we use it for consistency.
        for (int i = 0; i < PARENT_COUNT; i++) {
            Thread parent = virtualThreadFactory.newThread(() -> runParent(latch));
            parent.start();
        }

        logger.info("Main: started {} parent threads. Waiting {} ms for them (and their children) to run...",
                PARENT_COUNT, MAIN_WAIT_MS);
        Thread.sleep(MAIN_WAIT_MS);

        logger.info("Main: waiting for all {} tasks (parents + children) to finish...", PARENT_COUNT * 2);
        latch.await();
        logger.info("Main: all done. Total: {} parent + {} child = 6 virtual threads.",
                PARENT_COUNT, PARENT_COUNT);
    }

    /**
     * Each parent: logs start, creates ONE child using the shared ThreadFactory, logs end.
     * Using the SAME ThreadFactory from multiple parent threads concurrently is safe.
     */
    private static void runParent(CountDownLatch latch) {
        logger.info("PARENT STARTED | thread={}", Thread.currentThread());
        try {
            // Child is created using the shared ThreadFactory (thread-safe).
            // Do NOT use a shared Thread.Builder here; it is not safe for concurrent use.
            Thread child = virtualThreadFactory.newThread(() -> runChild(latch));
            child.start();
            // Optionally wait for child; for this demo we only need to observe both running.
        } finally {
            latch.countDown();
            logger.info("PARENT ENDED   | thread={}", Thread.currentThread());
        }
    }

    private static void runChild(CountDownLatch latch) {
        logger.info("  CHILD STARTED | thread={}", Thread.currentThread());
        try {
            Thread.sleep(CHILD_SLEEP_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            latch.countDown();
            logger.info("  CHILD ENDED   | thread={}", Thread.currentThread());
        }
    }
}

