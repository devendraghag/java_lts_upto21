package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Cached Thread Pool Idle Timeout
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Cached workers expire after 60 idle seconds by default.
 *
 * Why do we need it?
 * Handle short bursts with an independently enforced admission limit.
 *
 * How does it work internally?
 * Shorten the setting and sample until retirement. A SynchronousQueue hands tasks directly to idle
 * platform workers. A failed handoff creates another worker up to Integer.MAX_VALUE. Idle workers
 * normally retire after 60 seconds. The default handler rejects after shutdown.
 *
 * Step-by-step execution:
 * 1. Read the factory default timeout.
 * 2. Shorten it and run a job.
 * 3. Sample idle retirement up to the deadline.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: An idle worker can immediately accept a new request.
 *
 * Disadvantages: A burst of blocked tasks can create excessive platform threads.
 *
 * Common mistakes: Publishing one run as a production throughput guarantee.
 *
 * Interview questions: What eventually happens to an unused cached worker?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] default seconds=60
 * [pool-1-thread-1] short job
 * [main] workers=0 active~0 queued=0
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P08_CachedThreadPoolIdleTimeout {
    public static void main(String[] args) throws Exception {
        // Read the factory default timeout.
        try (var pool = (ThreadPoolExecutor) Executors.newCachedThreadPool()) {
            log("default seconds=" + pool.getKeepAliveTime(TimeUnit.SECONDS));
            pool.setKeepAliveTime(25, TimeUnit.MILLISECONDS);
            pool.submit(() -> log("short job")).get();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (pool.getPoolSize() > 0 && System.nanoTime() < deadline) TimeUnit.MILLISECONDS.sleep(5);
            status(pool);
        }
    }

    private static void status(ThreadPoolExecutor pool) {
        log("workers=" + pool.getPoolSize() + " active~" + pool.getActiveCount()
                + " queued=" + pool.getQueue().size());
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
