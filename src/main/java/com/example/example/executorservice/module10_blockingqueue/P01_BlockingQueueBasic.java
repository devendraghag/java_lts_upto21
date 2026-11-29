package com.example.example.executorservice.module10_blockingqueue;

import java.util.concurrent.*;

/**
 * Topic: Blocking Queue Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * put and take can wait for space or data.
 *
 * Why do we need it?
 * Buffer work between stages of a pipeline.
 *
 * How does it work internally?
 * poll returns immediately when empty.
 *
 * Step-by-step execution:
 * 1. Put a value into a queue.
 * 2. Take that value.
 * 3. Poll the now-empty queue.
 *
 * Architecture diagram:
 * <pre>{@code
 * Producer -> queue -> consumer
 * }</pre>
 *
 * Real-world use case: Buffer work between stages of a pipeline.
 *
 * Advantages: A queue defines admission and retrieval rules.
 *
 * Disadvantages: Backlogs consume memory and waiting time.
 *
 * Common mistakes: Treating an approximate size as a reservation.
 *
 * Interview questions: Which queue operation waits for data?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] order
 * [main] empty poll=null
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P01_BlockingQueueBasic {
    public static void main(String[] args) throws Exception {
        // Put a value into a queue.
        BlockingQueue<String> jobs = new ArrayBlockingQueue<>(2);
        jobs.put("order");
        log(jobs.take());
        log("empty poll=" + jobs.poll());
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
