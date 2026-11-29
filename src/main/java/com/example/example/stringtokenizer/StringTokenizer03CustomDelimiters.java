package com.example.example.stringtokenizer;

import java.util.StringTokenizer;

/** Easy: each character in the delimiter string is a separator. */
public class StringTokenizer03CustomDelimiters {
    public static void main(String[] args) {
        StringTokenizer cities = new StringTokenizer("Pune,Mumbai;Delhi|Chennai", ",;|");
        while (cities.hasMoreTokens()) {
            System.out.println(cities.nextToken());
        }
    }
}
