package com.example.shopflow.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.apache.commons.lang.StringUtils;

public final class ReportFormatter {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private ReportFormatter() {
    }

    public static String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(ISO);
    }

    public static String pad(String text, int width) {
        return StringUtils.leftPad(text, width);
    }

    public static int parseQuietly(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
        }
        return 0;
    }
}
