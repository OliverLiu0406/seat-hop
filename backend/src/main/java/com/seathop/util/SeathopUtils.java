package com.seathop.util;

import java.security.SecureRandom;

public final class SeathopUtils {
    private SeathopUtils() {
    }

    private static final String CHARS = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * generate a random String based on CHARS in length n
     * 
     * @param n
     * @return n-length random String based on CHARS (invalid input will return
     *         null)
     */
    public static String randomString(int n) {
        if (n < 0)
            return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
