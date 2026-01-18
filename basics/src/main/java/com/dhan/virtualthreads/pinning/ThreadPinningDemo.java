package com.dhan.virtualthreads.pinning;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;

/**
 * Thread Pinning Demo
 * 
 * This demo reproduces the virtual thread pinning problem that existed in Java 21-23.
 * 
 * WHAT IS THREAD PINNING?
 * -----------------------
 * When a virtual thread enters a synchronized block/method, it cannot be unmounted
 * from its carrier thread. The virtual thread remains "pinned" to the carrier thread
 * until it exits the synchronized section. This prevents the carrier thread from
 * picking up other virtual threads, causing starvation.
 * 
 * THE PROBLEM (Java 21-23):
 * -------------------------
 * - Virtual threads that enter synchronized blocks get pinned to carrier threads
 * - Pinned threads block their carrier threads from scheduling other virtual threads
 * - If all carrier threads are pinned, no other virtual threads can make progress
 * - This defeats the purpose of virtual threads for I/O-bound workloads
 * 
 * THE FIX (Java 24+):
 * -------------------
 * Java 24 introduced improvements to reduce pinning in many cases, allowing
 * virtual threads to be unmounted even when in synchronized blocks (in certain
 * scenarios). However, pinning can still occur in some cases.
 * 
 * THIS DEMO:
 * ----------
 * - Task A: updateSharedDocument() - uses synchronized, takes 10 seconds
 * - Task B: fetchUserProfile() - no synchronization, takes 1 second
 * - Launches 50 threads for Task A, 3 threads for Task B
 * 
 * EXPECTED BEHAVIOR:
 * -----------------
 * Platform Threads: Both tasks make progress concurrently
 * Virtual Threads (Java 21-23): Task B starves because all carrier threads are pinned
 * Virtual Threads (Java 24+): Task B should make progress (improved behavior)
 */
public class ThreadPinningDemo {
    private static final Logger logger = LoggerFactory.getLogger(ThreadPinningDemo.class);

    /**
     * Task A: Update shared document
     * 
     * This method uses synchronized to protect shared state.
     * In Java 21-23, virtual threads entering this method get PINNED to their
     * carrier thread and cannot be unmounted until the synchronized block completes.
     * 
     * This means:
     * - The carrier thread is blocked for the entire 10 seconds
     * - The carrier thread cannot pick up other virtual threads during this time
     * - If all carrier threads are pinned, other virtual threads starve
     */
    public static synchronized void updateSharedDocument() {
        logger.info("UPDATE STARTED | thread={}", Thread.currentThread());
        try {
            // Simulate I/O operation (e.g., database update, file write)
            Thread.sleep(Duration.ofSeconds(10));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("UPDATE interrupted");
        }
        logger.info("UPDATE ENDED   | thread={}", Thread.currentThread());
    }

    /**
     * Task B: Fetch user profile
     * 
     * This method does NOT use synchronization - it's a simple read operation.
     * It should be able to run concurrently with other tasks.
     * 
     * However, in Java 21-23 with virtual threads:
     * - If all carrier threads are pinned by Task A (synchronized methods)
     * - Task B cannot execute because no carrier threads are available
     * - Task B starves even though it doesn't need synchronization
     */
    public static void fetchUserProfile() {
        logger.info("FETCH STARTED  | thread={}", Thread.currentThread());
        try {
            // Simulate I/O operation (e.g., database read, API call)
            Thread.sleep(Duration.ofSeconds(1));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("FETCH interrupted");
        }
        logger.info("FETCH ENDED    | thread={}", Thread.currentThread());
    }

    /**
     * Runs the demo with the specified thread builder.
     * 
     * @param builder Thread builder (platform or virtual)
     * @param threadType Description of thread type for logging
     * @throws InterruptedException if interrupted
     */
    private static void runDemo(Thread.Builder builder, String threadType) throws InterruptedException {
        logger.info("\n" + "=".repeat(70));
        logger.info("Running demo with {} threads", threadType);
        logger.info("=".repeat(70));
        
        // We launch 50 threads for updateSharedDocument and 3 for fetchUserProfile
        final int UPDATE_THREADS = 50;
        final int FETCH_THREADS = 3;
        final int TOTAL_THREADS = UPDATE_THREADS + FETCH_THREADS;
        
        CountDownLatch latch = new CountDownLatch(TOTAL_THREADS);

        // Launch 50 threads for updateSharedDocument (synchronized, takes 10s each)
        logger.info("Launching {} threads for updateSharedDocument (synchronized, 10s each)", UPDATE_THREADS);
        for (int i = 0; i < UPDATE_THREADS; i++) {
            int taskId = i;
            builder.start(() -> {
                try {
                    updateSharedDocument();
                } finally {
                    latch.countDown();
                }
            });
        }

        // Launch 3 threads for fetchUserProfile (no sync, takes 1s each)
        logger.info("Launching {} threads for fetchUserProfile (no synchronization, 1s each)", FETCH_THREADS);
        for (int i = 0; i < FETCH_THREADS; i++) {
            int taskId = i;
            builder.start(() -> {
                try {
                    fetchUserProfile();
                } finally {
                    latch.countDown();
                }
            });
        }

        logger.info("\nObserving behavior for 15 seconds...");
        logger.info("Watch the logs to see which tasks make progress:\n");
        
        // Wait 15 seconds to observe behavior
        Thread.sleep(15000);
        
        logger.info("\n15 seconds elapsed. Waiting for all tasks to complete...");
        latch.await();
        
        logger.info("All tasks completed for {} threads", threadType);
    }

    public static void main(String[] args) throws InterruptedException {
        String javaVersion = System.getProperty("java.version");
        logger.info("=".repeat(70));
        logger.info("THREAD PINNING DEMO");
        logger.info("=".repeat(70));
        logger.info("Java Version: {}", javaVersion);
        logger.info("Available Processors: {}", Runtime.getRuntime().availableProcessors());
        logger.info("\nThis demo shows the thread pinning issue in virtual threads.");
        logger.info("Java 21-23: Virtual threads get pinned in synchronized blocks");
        logger.info("Java 24+: Improved behavior (pinning reduced in many cases)");
        logger.info("=".repeat(70));

        // Test 1: Platform Threads
        // Platform threads are scheduled by the OS, so both tasks make progress
        logger.info("\n>>> TEST 1: PLATFORM THREADS <<<");
        logger.info("Expected: Both tasks make progress concurrently");
        logger.info("Reason: OS scheduler can switch between all platform threads");
        runDemo(Thread.ofPlatform().name("platform-", 1), "PLATFORM");

        // Small delay between tests
        Thread.sleep(2000);

        // Test 2: Virtual Threads
        // In Java 21-23: Virtual threads get pinned, causing starvation
        // In Java 24+: Improved behavior, but may still show some pinning
        logger.info("\n>>> TEST 2: VIRTUAL THREADS <<<");
        if (javaVersion.startsWith("21.") || javaVersion.startsWith("22.") || javaVersion.startsWith("23.")) {
            logger.info("Expected (Java 21-23): fetchUserProfile may starve due to pinning");
            logger.info("Reason: All carrier threads get pinned by synchronized updateSharedDocument");
        } else {
            logger.info("Expected (Java 24+): Both tasks should make progress (improved behavior)");
            logger.info("Reason: Java 24+ reduces pinning in many synchronized scenarios");
        }
        runDemo(Thread.ofVirtual().name("virtual-", 1), "VIRTUAL");

        logger.info("\n" + "=".repeat(70));
        logger.info("DEMO COMPLETE");
        logger.info("=".repeat(70));
        logger.info("\nKEY OBSERVATIONS:");
        logger.info("- Platform threads: Both UPDATE and FETCH tasks run concurrently");
        logger.info("- Virtual threads (Java 21-23): FETCH tasks may starve");
        logger.info("- Virtual threads (Java 24+): FETCH tasks should run (improved)");
        logger.info("\nSOLUTION: Use java.util.concurrent locks instead of synchronized");
        logger.info("when working with virtual threads to avoid pinning.");
        logger.info("=".repeat(70));
    }
}

