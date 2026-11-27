package com.errorlab.vyavharbook.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyUtils {
    private static final Locale INDIA = new Locale("en", "IN");

    private CurrencyUtils() {}

    public static String formatPaise(long paise) {
        NumberFormat format = NumberFormat.getCurrencyInstance(INDIA);
        format.setMinimumFractionDigits(paise % 100 == 0 ? 0 : 2);
        format.setMaximumFractionDigits(2);
        return format.format(BigDecimal.valueOf(paise, 2));
    }

    public static long parseRupeesToPaise(String text) {
        if (text == null || text.trim().isEmpty()) return 0;
        BigDecimal rupees = new BigDecimal(text.replace(",", "").trim());
        return rupees.movePointRight(2).longValueExact();
    }
}
