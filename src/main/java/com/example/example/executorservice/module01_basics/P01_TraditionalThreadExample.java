package com.example.example.executorservice.module01_basics;


/**
 * Topic: Traditional Thread
 *
 * Difficulty: Beginner
 *
 * What is it?
 * A platform thread has its own execution stack.
 *
 * Why do we need it?
 * Run independent reports.
 *
 * How does it work internally?
 * start asks the JVM to schedule run. Calling run directly uses the caller.
 *
 * Step-by-step execution:
 * 1. Define the thread's run method.
 * 2. Start the worker.
 * 3. Join it before leaving main.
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
 * Interview questions: What changes when you replace start with run?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [report] report ready
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P01_TraditionalThreadExample {
    public static void main(String[] args) throws Exception {
        // Define the thread's run method.
        Thread worker = new Thread("report") {
            @Override public void run() { log("report ready"); }
        };
        worker.start();
        worker.join();
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
