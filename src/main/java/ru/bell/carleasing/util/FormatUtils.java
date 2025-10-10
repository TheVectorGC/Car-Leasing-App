package ru.bell.carleasing.util;

import ru.bell.carleasing.util.validation.ValidationPatterns;

public class FormatUtils {
    public static String formatPassportNumber(String passportNumber) {
        if (passportNumber == null) return null;
        if (!ValidationPatterns.PASSPORT_PATTERN.matcher(passportNumber).matches()) {
            throw new IllegalArgumentException("Invalid passport number.");
        }
        String replaced = passportNumber.replaceAll("\\s+", "");

        return replaced.substring(0, 4) + " " + replaced.substring(4);
    }
    private FormatUtils() {}
}
