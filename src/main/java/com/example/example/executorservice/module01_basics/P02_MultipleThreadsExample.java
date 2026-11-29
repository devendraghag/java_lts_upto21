package com.example.example.executorservice.module01_basics;


/**
 * Topic: Multiple Threads
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Two started threads can make independent progress.
 *
 * Why do we need it?
 * Run independent reports.
 *
 * How does it work internally?
 * Joining both waits for their completion without choosing which prints first.
 *
 * Step-by-step execution:
 * 1. Create alpha and beta.
 * 2. Start both before waiting.
 * 3. Join both to finish the run.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> Thread.start -> run -> join
 * }</pre>
 *
 * Real-world use case: Run independent reports.
 *
 * Advantages: Separates task code from scheduling.
 *
 * Disadvantages: Thread startup and coordination cost time.
 *
 * Common mistakes: Calling run directly executes on the caller.
 *
 * Interview questions: Can you predict which of two started threads prints first?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [alpha] first
 * [beta] second
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P02_MultipleThreadsExample {
    public static void main(String[] args) throws Exception {
        // Create alpha and beta.
        var first = new Thread(() -> log("first"), "alpha");
        var second = new Thread(() -> log("second"), "beta");
        first.start();
        second.start();
        first.join();
        second.join();
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
