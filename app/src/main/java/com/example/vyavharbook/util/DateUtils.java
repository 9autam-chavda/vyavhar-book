package com.errorlab.vyavharbook.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    public static String formatDate(long millis) {
        // Use Locale.getDefault() which is updated by AppCompat per-app language
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        return dateFormat.format(new Date(millis));
    }
}