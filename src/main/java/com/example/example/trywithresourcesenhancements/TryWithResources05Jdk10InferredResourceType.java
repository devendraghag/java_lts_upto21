package com.example.example.trywithresourcesenhancements;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

/** JDK 10 added local type inference, including for declarations in a resource header. */
public class TryWithResources05Jdk10InferredResourceType {
    public static void main(String[] args) throws IOException {
        try (var reader = new BufferedReader(new StringReader("inferred BufferedReader"))) {
            System.out.println(reader.readLine());
        }
    }
}
