package com.seathop.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class SeathopUtilsTest {

    @Test
    void randomString_length8_returns8CharString() {
        String result = SeathopUtils.randomString(8);
        assertEquals(8, result.length());
    }

    @Test
    void randomString_lengthNeg8_returnsNull() {
        assertNull(SeathopUtils.randomString(-8));
    }

    @Test
    void randomString_length0_returns0CharString() {
        String result = SeathopUtils.randomString(0);
        assertEquals(0, result.length());
    }
}
