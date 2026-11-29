package com.example.example.stringtokenizer;

import java.util.StringTokenizer;

/** Intermediate: convert each token into a number and accumulate a total. */
public class StringTokenizer07SumScores {
    public static void main(String[] args) {
        StringTokenizer scores = new StringTokenizer("15, 20, 12", ",");
        int total = 0;
        while (scores.hasMoreTokens()) {
            int score = Integer.parseInt(scores.nextToken().trim());
            total += score;
        }
        System.out.println("Total score: " + total);
    }
}
