package com.example.example.trywithresourcesenhancements;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

/** JDK 7 introduced try-with-resources. A resource declared in the header closes on exit. */
public class TryWithResources01Jdk7ResourceDeclaration {
    public static void main(String[] args) throws IOException {
        try (BufferedReader reader = new BufferedReader(new StringReader("first line"))) {
            System.out.println(reader.readLine());
        }
    }
}
