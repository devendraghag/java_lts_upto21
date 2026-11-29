package com.example.example.stringtokenizer;

import java.util.StringTokenizer;

/** Easy: countTokens reports how many tokens remain without consuming them. */
public class StringTokenizer02CountRemaining {
    public static void main(String[] args) {
        StringTokenizer words = new StringTokenizer("red green blue");
        System.out.println("Before reading: " + words.countTokens());
        System.out.println("First word: " + words.nextToken());
        System.out.println("After reading: " + words.countTokens());
    }
}
