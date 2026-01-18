package com.dhan.virtualthreads.cpuintensivetask;

import com.dhan.virtualthreads.util.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Task {
    private static final Logger logger = LoggerFactory.getLogger(Task.class);

    public static int findFibonacci(int n) {
        if (n <= 1) {
            return n;
        }
        return findFibonacci(n - 1) + findFibonacci(n - 2);
    }

    public static void cpuIntensiveTask(int n) {
        logger.info("START task n={} | currentThread={}", n, Thread.currentThread());
        
        long executionTime = CommonUtils.timer(() -> {
            int result = findFibonacci(n);
            logger.debug("Fibonacci({}) = {}", n, result);
        });
        
        logger.info("END task n={} | executionTime={}ms | currentThread={}", 
                n, executionTime, Thread.currentThread());
    }
}

