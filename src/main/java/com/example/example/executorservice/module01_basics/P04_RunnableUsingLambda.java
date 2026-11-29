package com.example.example.executorservice.module01_basics;


/**
 * Topic: Runnable Using Lambda
 *
 * Difficulty: Beginner
 *
 * What is it?
 * A lambda implements the single abstract run method.
 *
 * Why do we need it?
 * Run independent reports.
 *
 * How does it work internally?
 * Assigning the lambda does not start a thread.
 *
 * Step-by-step execution:
 * 1. Assign the lambda to Runnable.
 * 2. Start a named worker with that task.
 * 3. Wait for it to finish.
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
 * Interview questions: What controls runnable using lambda in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [mailer] receipt sent
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P04_RunnableUsingLambda {
    public static void main(String[] args) throws Exception {
        // Assign the lambda to Runnable.
        Runnable receipt = () -> log("receipt sent");
        Thread worker = new Thread(receipt, "mailer");
        worker.start();
        worker.join();
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
