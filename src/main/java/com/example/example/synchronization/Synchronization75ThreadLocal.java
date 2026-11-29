package com.example.example.synchronization;

/**
 * A request handler stores a trace ID that is private to the current worker thread.
 * Execution: Simulate consecutive requests on a reused worker and verify cleanup after each.
 * Interview point: Useful for request context; pooled threads retain old values unless remove runs
 * in finally.
 * Expected output: A | cleared | B | cleared
 */
public class Synchronization75ThreadLocal {
    private static final ThreadLocal<String> trace = new ThreadLocal<>();

    private static void handle(String id) {
        trace.set(id);
        try {
            System.out.println(trace.get());
        } finally {
            trace.remove();
        }
        if (trace.get() == null) {
            System.out.println("cleared");
            trace.remove(); // get() initialized a fresh null entry.
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread handler = Thread.ofPlatform().name("handler").start(() -> {
            handle("A");
            handle("B");
        });
        handler.join();
    }
}
