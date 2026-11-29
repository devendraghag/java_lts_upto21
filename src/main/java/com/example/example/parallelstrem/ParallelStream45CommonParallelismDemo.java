package com.example.example.parallelstrem;

import java.util.concurrent.ForkJoinPool;

/**
 * Advanced 45. Compare a pool's target parallelism with the number of workers currently created.
 *
 * Walkthrough: Inspect the shared pool before dispatching work. Compare the target with its
 * current worker count.
 *
 * Use case: Check a service's effective common-pool settings.
 * Interview point: The common pool is shared. Do not close it from application code.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: common pool before this demo submits work
 * Target parallelism: 7
 * Current pool size: 0
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream45CommonParallelismDemo {

    public static void main(String[] args) {
        var common = ForkJoinPool.commonPool();
        System.out.println("Input: " + "common pool before this demo submits work");

        // Inspect the shared pool before dispatching work.
        System.out.println("Target parallelism: " + ForkJoinPool.getCommonPoolParallelism());
        System.out.println("Current pool size: " + common.getPoolSize());
    }
}
