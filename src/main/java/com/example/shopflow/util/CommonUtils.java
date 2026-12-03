package com.example.shopflow.util;

import com.example.shopflow.domain.Customer;
import com.example.shopflow.service.CustomerService;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;

public final class CommonUtils {

    private static final Joiner ID_JOINER = Joiner.on(",").skipNulls();
    private static final Splitter CSV_SPLITTER = Splitter.on(',').trimResults().omitEmptyStrings();
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private CommonUtils() {
    }

    public static boolean isBlankText(String value) {
        return StringUtils.isBlank(value);
    }

    public static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    public static String trimToNull(String value) {
        return StringUtils.trimToNull(value);
    }

    public static String toUpperSafe(String value) {
        return value == null ? null : value.toUpperCase(Locale.ROOT);
    }

    public static String safeLower(String value) {
        return value == null ? null : value.toLowerCase(Locale.ROOT);
    }

    public static <T> T defaultIfNull(T value, T fallback) {
        return value != null ? value : fallback;
    }

    public static <T> T firstNonNull(T first, T second) {
        return first != null ? first : second;
    }

    public static boolean isEmptyCollection(Collection<?> items) {
        return CollectionUtils.isEmpty(items);
    }

    public static boolean isEmptyMap(Map<?, ?> map) {
        return MapUtils.isEmpty(map);
    }

    public static String joinIds(List<Long> ids) {
        return ID_JOINER.join(ids);
    }

    public static List<String> splitCsv(String line) {
        return CSV_SPLITTER.splitToList(nullToEmpty(line));
    }

    public static List<Long> uniqueIds(List<Long> ids) {
        return new ArrayList<>(new LinkedHashSet<>(ids));
    }

    public static BigDecimal round2(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal percent(BigDecimal part, BigDecimal whole) {
        if (whole == null || whole.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return part.multiply(HUNDRED).divide(whole, 2, RoundingMode.HALF_UP);
    }

    public static boolean isPositive(BigDecimal value) {
        return value != null && value.signum() > 0;
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) {
            return email;
        }
        return email.charAt(0) + "***" + email.substring(at);
    }

    public static String normalizeSku(String sku) {
        if (sku == null) {
            return null;
        }
        return sku.trim().toUpperCase(Locale.ROOT).replace(' ', '-');
    }

    public static String slugify(String text) {
        return nullToEmpty(text).trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    }

    public static String truncate(String text, int max) {
        String safe = nullToEmpty(text);
        return safe.length() <= max ? safe : safe.substring(0, max) + "...";
    }

    public static boolean containsIgnoreCase(String text, String part) {
        return StringUtils.containsIgnoreCase(text, part);
    }

    public static String padRight(String text, int width) {
        return StringUtils.rightPad(text, width);
    }

    public static String requireText(String value, String field) {
        if (isBlankText(value)) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }

    public static boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    public static int countOf(String text, char symbol) {
        int count = 0;
        for (int i = 0; i < nullToEmpty(text).length(); i++) {
            if (text.charAt(i) == symbol) {
                count++;
            }
        }
        return count;
    }

    public static String capitalize(String text) {
        return StringUtils.capitalize(nullToEmpty(text));
    }

    public static String repeat(String text, int times) {
        return StringUtils.repeat(nullToEmpty(text), times);
    }

    public static BigDecimal sumOf(List<BigDecimal> values) {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal value : values) {
            if (value != null) {
                total = total.add(value);
            }
        }
        return total;
    }

    public static boolean startsWithAny(String text, String... prefixes) {
        if (text == null) {
            return false;
        }
        for (String prefix : prefixes) {
            if (text.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    public static int orDefaultInt(Integer value, int fallback) {
        return value == null ? fallback : value;
    }

    public static String stripNonDigits(String text) {
        return nullToEmpty(text).replaceAll("\\D", "");
    }

    public static boolean isValidZip(String zip) {
        return nullToEmpty(zip).matches("\\d{4}[A-Z]{2}|\\d{4,5}");
    }

    public static String joinWords(List<String> parts) {
        return Joiner.on(' ').skipNulls().join(parts);
    }

    public static <T extends Comparable<T>> T maxOf(T first, T second) {
        return first.compareTo(second) >= 0 ? first : second;
    }

    public static String describeCustomer(Long id) {
        Customer customer = SpringContextHolder.getBean(CustomerService.class).getCustomer(id);
        return customer.getName() + " <" + customer.getEmail() + ">";
    }
}
