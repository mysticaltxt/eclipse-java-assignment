package com.shellfish.clicker.service;

import java.text.NumberFormat;
import java.util.Locale;

public class NumberFormatter {

    private static final NumberFormat FORMAT =
            NumberFormat.getIntegerInstance(
                    Locale.forLanguageTag("id-ID")
            );


    public static String format(int angka) {

        return FORMAT.format(angka);
    }
}