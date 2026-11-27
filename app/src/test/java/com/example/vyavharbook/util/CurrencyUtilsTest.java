package com.errorlab.vyavharbook.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class CurrencyUtilsTest {

    @Test
    public void parsesIndianGroupedRupeesToPaise() {
        assertEquals(12_345_678L, CurrencyUtils.parseRupeesToPaise("1,23,456.78"));
    }

    @Test
    public void acceptsWholeRupeesAndZero() {
        assertEquals(250_000L, CurrencyUtils.parseRupeesToPaise("2500"));
        assertEquals(0L, CurrencyUtils.parseRupeesToPaise(""));
    }

    @Test
    public void rejectsFractionSmallerThanPaise() {
        assertThrows(ArithmeticException.class,
                () -> CurrencyUtils.parseRupeesToPaise("12.345"));
    }

    @Test
    public void rejectsInvalidAmount() {
        assertThrows(NumberFormatException.class,
                () -> CurrencyUtils.parseRupeesToPaise("12 rupees"));
    }
}
