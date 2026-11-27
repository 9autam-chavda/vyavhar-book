package com.errorlab.vyavharbook.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;

import org.junit.Test;

import java.util.Arrays;

public class LedgerMathTest {

    @Test
    public void gaveIncreasesLenaBalance() {
        assertEquals(250_000L, LedgerMath.transactionDeltaPaise(
                KhataTransactionEntity.TYPE_YOU_GAVE, 250_000L));
    }

    @Test
    public void receivedDecreasesLenaBalanceAndCrossesToDena() {
        long currentBalance = 50_000L;
        long delta = LedgerMath.transactionDeltaPaise(
                KhataTransactionEntity.TYPE_YOU_RECEIVED, 70_000L);
        assertEquals(-20_000L, LedgerMath.addBalance(currentBalance, delta));
    }

    @Test
    public void gaveCanMoveDenaBackToLena() {
        long currentBalance = -40_000L;
        long delta = LedgerMath.transactionDeltaPaise(
                KhataTransactionEntity.TYPE_YOU_GAVE, 55_000L);
        assertEquals(15_000L, LedgerMath.addBalance(currentBalance, delta));
    }

    @Test
    public void openingBalanceCanBeLenaDenaOrSettled() {
        assertEquals(12_345L, LedgerMath.openingBalanceDeltaPaise(12_345L, false));
        assertEquals(-12_345L, LedgerMath.openingBalanceDeltaPaise(12_345L, true));
        assertEquals(0L, LedgerMath.openingBalanceDeltaPaise(0L, false));
    }

    @Test
    public void rejectsZeroOrNegativeTransactionAmounts() {
        assertThrows(IllegalArgumentException.class, () -> LedgerMath.transactionDeltaPaise(
                KhataTransactionEntity.TYPE_YOU_GAVE, 0L));
        assertThrows(IllegalArgumentException.class, () -> LedgerMath.transactionDeltaPaise(
                KhataTransactionEntity.TYPE_YOU_RECEIVED, -1L));
    }

    @Test
    public void rejectsUnsupportedTransactionTypes() {
        assertThrows(IllegalArgumentException.class, () -> LedgerMath.transactionDeltaPaise(0, 1L));
    }

    @Test
    public void detectsBalanceOverflow() {
        assertThrows(ArithmeticException.class, () -> LedgerMath.addBalance(Long.MAX_VALUE, 1L));
    }

    @Test
    public void dashboardTotalsSeparateLenaDenaAndNet() {
        LedgerMath.DashboardTotals totals = LedgerMath.dashboardTotals(
                Arrays.asList(250_000L, -90_000L, 0L, 50_000L));
        assertEquals(300_000L, totals.lenaPaise);
        assertEquals(90_000L, totals.denaPaise);
        assertEquals(210_000L, totals.netBalancePaise);
    }

    @Test
    public void dashboardCanBeNetPayableEvenWhenLenaExists() {
        LedgerMath.DashboardTotals totals = LedgerMath.dashboardTotals(
                Arrays.asList(100_000L, -160_000L));
        assertEquals(100_000L, totals.lenaPaise);
        assertEquals(160_000L, totals.denaPaise);
        assertEquals(-60_000L, totals.netBalancePaise);
    }
}
