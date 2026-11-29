package com.example.example.synchronization;

/**
 * A print service needs one lazily created dispatcher shared by all callers.
 * Execution: Ask the holder and synchronized factory twice each; each factory returns one stable
 * instance.
 * Interview point: A static holder uses JVM class initialization for safe publication. A
 * synchronized accessor is simpler but locks each call.
 * Expected output: Holder: true | Synchronized: true
 */
public class Synchronization80ThreadSafeSingleton {
    private static class Dispatcher {
        private Dispatcher() {}

        private static class Holder {
            private static final Dispatcher INSTANCE = new Dispatcher();
        }

        private static Dispatcher instance() {
            return Holder.INSTANCE;
        }
    }

    private static class Registry {
        private static Registry singleton;

        private Registry() {}

        private static synchronized Registry instance() {
            if (singleton == null) {
                singleton = new Registry();
            }
            return singleton;
        }
    }

    public static void main(String[] args) {
        System.out.println("Holder: " + (Dispatcher.instance() == Dispatcher.instance()));
        System.out.println("Synchronized: " + (Registry.instance() == Registry.instance()));
    }
}
