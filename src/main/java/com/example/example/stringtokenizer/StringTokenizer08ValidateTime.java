package com.example.example.stringtokenizer;

import java.util.StringTokenizer;

/** Challenge: keep the colon token so a missing or repeated separator can be detected. */
public class StringTokenizer08ValidateTime {
    public static void main(String[] args) {
        for (String input : new String[]{"09:45", "09::45", "24:00", "12:", "ab:10"}) {
            System.out.println(input + " -> " + (isValidTime(input) ? "valid" : "invalid"));
        }
    }

    private static boolean isValidTime(String input) {
        StringTokenizer parts = new StringTokenizer(input, ":", true);
        if (parts.countTokens() != 3) {
            return false;
        }
        String hours = parts.nextToken();
        String separator = parts.nextToken();
        String minutes = parts.nextToken();
        if (!separator.equals(":") || !hours.matches("[0-9]{2}") || !minutes.matches("[0-9]{2}")) {
            return false;
        }
        return Integer.parseInt(hours) < 24 && Integer.parseInt(minutes) < 60;
    }
}
