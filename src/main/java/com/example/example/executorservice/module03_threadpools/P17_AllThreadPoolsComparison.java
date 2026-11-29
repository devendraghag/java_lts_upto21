package com.example.example.executorservice.module03_threadpools;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: All Thread Pools Comparison
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Factories choose capacity, queueing and lifetime policies.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * Compare the runtime class and execution thread.
 *
 * Step-by-step execution:
 * 1. Instantiate each factory in turn.
 * 2. Run one probe per executor.
 * 3. Compare runtime class and worker identity.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: Virtual threads allow sequential code to park without dedicated OS threads for many
 * waits.
 *
 * Disadvantages: CPU and downstream capacity remain shared limits.
 *
 * Common mistakes: Pooling virtual threads as a substitute for connection admission control.
 *
 * Interview questions: What controls all thread pools comparison in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] ThreadPoolExecutor
 * [pool-2-thread-1] AutoShutdownDelegatedExecutorService
 * [pool-3-thread-1] ThreadPoolExecutor
 * [pool-4-thread-1] ScheduledThreadPoolExecutor
 * [pool-5-thread-1] DelegatedScheduledExecutorService
 * [ForkJoinPool-1-worker-1] ForkJoinPool
 * [Thread-0] ThreadPerTaskExecutor
 * [virtual-28] ThreadPerTaskExecutor
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P17_AllThreadPoolsComparison {
    public static void main(String[] args) throws Exception {
        // Instantiate each factory in turn.
        for (var factory : List.<java.util.function.Supplier<ExecutorService>>of(
                () -> Executors.newFixedThreadPool(2), Executors::newSingleThreadExecutor,
                Executors::newCachedThreadPool, () -> Executors.newScheduledThreadPool(2),
                Executors::newSingleThreadScheduledExecutor, () -> Executors.newWorkStealingPool(2),
                () -> Executors.newThreadPerTaskExecutor(Thread.ofPlatform().factory()),
                Executors::newVirtualThreadPerTaskExecutor)) {
            try (var service = factory.get()) {
                service.submit(() -> log(service.getClass().getSimpleName())).get();
            }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
