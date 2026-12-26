package com.shellfish.clicker.service;

import java.text.DecimalFormat;

public final class NumberFormatter {
    private NumberFormatter() {}

    public static String format(double value) {
        if (value < 1000) return new DecimalFormat("#,##0.##").format(value);
        String[] suffix = {"K", "M", "B", "T", "Qa", "Qi"};
        int index = -1;
        double number = value;
        while (number >= 1000 && index < suffix.length - 1) {
            number /= 1000;
            index++;
        }
        return new DecimalFormat("0.##").format(number) + suffix[index];
    }
}
