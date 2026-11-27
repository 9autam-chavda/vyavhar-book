package com.errorlab.vyavharbook.util;

import com.errorlab.vyavharbook.data.entity.KhataTransactionEntity;

public final class LedgerMath {
    private LedgerMath() {}

    public static long transactionDeltaPaise(int type, long amountPaise) {
        if (amountPaise <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero");
        }
        if (type == KhataTransactionEntity.TYPE_YOU_GAVE) return amountPaise;
        if (type == KhataTransactionEntity.TYPE_YOU_RECEIVED) return Math.negateExact(amountPaise);
        throw new IllegalArgumentException("Unsupported transaction type");
    }

    public static long openingBalanceDeltaPaise(long amountPaise, boolean isDena) {
        if (amountPaise < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative");
        }
        return isDena ? Math.negateExact(amountPaise) : amountPaise;
    }

    public static long addBalance(long currentBalancePaise, long deltaPaise) {
        return Math.addExact(currentBalancePaise, deltaPaise);
    }

    public static DashboardTotals dashboardTotals(Iterable<Long> balancesPaise) {
        long lena = 0;
        long dena = 0;
        long net = 0;
        for (Long balanceValue : balancesPaise) {
            if (balanceValue == null) continue;
            long balance = balanceValue;
            if (balance > 0) lena = Math.addExact(lena, balance);
            else if (balance < 0) dena = Math.addExact(dena, Math.negateExact(balance));
            net = Math.addExact(net, balance);
        }
        return new DashboardTotals(lena, dena, net);
    }

    public static final class DashboardTotals {
        public final long lenaPaise;
        public final long denaPaise;
        public final long netBalancePaise;

        private DashboardTotals(long lenaPaise, long denaPaise, long netBalancePaise) {
            this.lenaPaise = lenaPaise;
            this.denaPaise = denaPaise;
            this.netBalancePaise = netBalancePaise;
        }
    }
}
