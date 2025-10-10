package ru.bell.carleasing.util.validation;

import java.util.regex.Pattern;

public class ValidationPatterns {
    public static final Pattern VIN_PATTERN = Pattern.compile("^[A-HJ-NPR-Z0-9]{17}$");
    public static final Pattern PASSPORT_PATTERN = Pattern.compile("^\\d{4}\\s?\\d{6}$");
    private ValidationPatterns() {}

}
