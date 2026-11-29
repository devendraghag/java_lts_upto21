package com.example.example.stringtokenizer;

import java.util.StringTokenizer;

/** Intermediate: pass true to return each delimiter as its own token. */
public class StringTokenizer05ReturnDelimiters {
    public static void main(String[] args) {
        StringTokenizer parts = new StringTokenizer("8+3-2", "+-", true);
        while (parts.hasMoreTokens()) {
            System.out.println(parts.nextToken());
        }
    }
}
