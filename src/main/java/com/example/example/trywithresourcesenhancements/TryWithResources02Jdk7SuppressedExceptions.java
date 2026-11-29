package com.example.example.trywithresourcesenhancements;

import java.io.IOException;

/** JDK 7 closes resources in reverse order and attaches close failures to the body failure. */
public class TryWithResources02Jdk7SuppressedExceptions {
    private static class Resource implements AutoCloseable {
        private final String name;

        Resource(String name) {
            this.name = name;
        }

        @Override
        public void close() throws IOException {
            throw new IOException("closing " + name);
        }
    }

    public static void main(String[] args) {
        try (Resource first = new Resource("first"); Resource second = new Resource("second")) {
            throw new IOException("reading data");
        } catch (IOException failure) {
            System.out.println("Primary failure: " + failure.getMessage());
            for (Throwable suppressed : failure.getSuppressed()) {
                System.out.println("Suppressed: " + suppressed.getMessage());
            }
        }
    }
}
