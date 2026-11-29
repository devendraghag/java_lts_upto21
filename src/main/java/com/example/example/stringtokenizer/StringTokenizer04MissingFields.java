package com.example.example.stringtokenizer;

import java.util.StringTokenizer;

/** Easy: repeated and trailing delimiters are skipped. Compare with split to see the missing fields. */
public class StringTokenizer04MissingFields {
    public static void main(String[] args) {
        String row = "A,,C,";
        StringTokenizer fields = new StringTokenizer(row, ",");
        while (fields.hasMoreTokens()) {
            System.out.println("Token: [" + fields.nextToken() + "]");
        }

        for (String field : row.split(",", -1)) {
            System.out.println("Field: [" + field + "]");
        }
    }
}
