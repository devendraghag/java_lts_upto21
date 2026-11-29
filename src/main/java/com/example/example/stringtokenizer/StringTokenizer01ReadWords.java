package com.example.example.stringtokenizer;

import java.util.StringTokenizer;

/** Easy: read words separated by spaces, tabs, or newlines. */
public class StringTokenizer01ReadWords {
    public static void main(String[] args) {
        StringTokenizer words = new StringTokenizer("Java  makes\tstrings\nreadable");
        while (words.hasMoreTokens()) {
            System.out.println(words.nextToken());
        }
    }
}
