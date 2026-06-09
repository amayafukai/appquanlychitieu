package com.example.quanlychitieu.utils;

import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyUtils {
    private static final NumberFormat FORMAT = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    private CurrencyUtils() {}

    public static String format(double amount) {
        return FORMAT.format(amount) + " đ";
    }
}
