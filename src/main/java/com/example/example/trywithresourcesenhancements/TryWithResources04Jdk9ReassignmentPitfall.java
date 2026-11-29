package com.example.example.trywithresourcesenhancements;

import java.io.StringReader;

/** A reassigned local cannot appear directly in a JDK 9 resource header. */
public class TryWithResources04Jdk9ReassignmentPitfall {
    public static void main(String[] args) throws java.io.IOException {
        StringReader selected = null;
        selected = new StringReader("selected reader");

        // try (selected) {} would fail because selected was assigned twice.
        try (StringReader reader = selected) {
            System.out.println("First character: " + (char) reader.read());
        }
    }
}
