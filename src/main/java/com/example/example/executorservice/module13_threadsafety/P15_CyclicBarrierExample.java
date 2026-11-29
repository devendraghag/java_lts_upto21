package com.example.example.executorservice.module13_threadsafety;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Cyclic Barrier
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A CyclicBarrier releases the whole group and resets for the next phase.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * Enough workers must be available for all parties.
 *
 * Step-by-step execution:
 * 1. Start two participants.
 * 2. Meet at the barrier twice.
 * 3. Observe one completion action per phase.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: What controls cyclic barrier in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-2] phase complete
 * [pool-1-thread-1] phase complete
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P15_CyclicBarrierExample {
    public static void main(String[] args) throws Exception {
        // Start two participants.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var barrier = new CyclicBarrier(2, () -> log("phase complete"));
            Callable<Void> participant = () -> {
                for (int phase = 0; phase < 2; phase++) barrier.await(2, TimeUnit.SECONDS);
                return null;
            };
            for (var result : pool.invokeAll(List.of(participant, participant))) result.get();
        }
    }


    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
