package com.example.example.executorservice.module01_basics;


/**
 * Topic: Runnable Interface
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Runnable describes work with no return value.
 *
 * Why do we need it?
 * Run independent reports.
 *
 * How does it work internally?
 * Thread supplies the execution context.
 *
 * Step-by-step execution:
 * 1. Define a receipt action.
 * 2. Give it to a named Thread.
 * 3. Start and join the thread.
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
 * Interview questions: Can a Runnable exist before any thread is created?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [mailer] send receipt
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P03_RunnableInterfaceExample {
    public static void main(String[] args) throws Exception {
        // Define a receipt action.
        Runnable task = new Runnable() {
            @Override public void run() { log("send receipt"); }
        };
        var worker = new Thread(task, "mailer");
        worker.start();
        worker.join();
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
