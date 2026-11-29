package com.example.example.trywithresourcesenhancements;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

/** JDK 9 lets the header reference final and effectively final resource variables directly. */
public class TryWithResources03Jdk9ExistingVariables {
    public static void main(String[] args) throws IOException {
        final BufferedReader first = new BufferedReader(new StringReader("explicitly final"));
        BufferedReader second = new BufferedReader(new StringReader("effectively final"));

        try (first; second) {
            System.out.println(first.readLine());
            System.out.println(second.readLine());
        }
    }
}
