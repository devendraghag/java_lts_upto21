package com.example.example.synchronization;

/**
 * Create an expensive settings object lazily and safely publish it through a volatile reference.
 * Execution: Read the volatile field, recheck under the class monitor, and construct once. Compare
 * references.
 * Interview point: The fast path avoids repeat locking; omitting volatile breaks safe publication
 * in this pattern.
 * Expected output: Same settings: true
 */
public class Synchronization72DoubleCheckedLocking {
    private static class Settings {}

    private static volatile Settings instance;

    private static Settings settings() {
        Settings result = instance;
        if (result == null) {
            synchronized (Synchronization72DoubleCheckedLocking.class) {
                result = instance;
                if (result == null) {
                    result = new Settings();
                    instance = result;
                }
            }
        }
        return result;
    }

    public static void main(String[] args) throws InterruptedException {
        Thread loader = Thread.ofPlatform().name("settings-loader").start(Synchronization72DoubleCheckedLocking::settings);
        Settings first = settings();
        loader.join();
        System.out.println("Same settings: " + (first == settings()));
    }
}
