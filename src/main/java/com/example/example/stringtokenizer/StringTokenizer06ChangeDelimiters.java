package com.example.example.stringtokenizer;

import java.util.StringTokenizer;

/** Intermediate: nextToken(String) changes the delimiter set for this and subsequent reads. */
public class StringTokenizer06ChangeDelimiters {
    public static void main(String[] args) {
        StringTokenizer entry = new StringTokenizer("owner=Ana;reviewer=Dev", "=");
        System.out.println("First key: " + entry.nextToken());
        // The cursor is before '='. Include both '=' and ';' when reading the value.
        System.out.println("First value: " + entry.nextToken("=;"));
        System.out.println("Second key: " + entry.nextToken());
        System.out.println("Second value: " + entry.nextToken());
    }
}
