package com.example.example.parallelstrem;


/**
 * Advanced 44. Read the processor count visible to the JVM when considering parallel workloads.
 *
 * Walkthrough: Obtain the current runtime. Read the JVM's view of processor capacity.
 *
 * Use case: Record the execution environment before timing a pipeline.
 * Interview point: Container limits and runtime configuration affect this figure. More processors
 * do not guarantee speedup.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: current JVM environment
 * Visible processors: 8
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream44AvailableProcessorsDemo {

    public static void main(String[] args) {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("Input: " + "current JVM environment");

        // Obtain the current runtime.
        System.out.println("Visible processors: " + runtime.availableProcessors());
    }
}
