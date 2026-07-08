package edu.univ.erp.util;

import java.util.regex.Pattern;

public final class ValidationUtils {
    private ValidationUtils() {}

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z .'-]{2,100}$");
    private static final Pattern ALPHANUM = Pattern.compile("^[A-Za-z0-9\\-_/ ]+$");
    private static final Pattern DIGITS = Pattern.compile("^[0-9]+$");

    public static boolean isEmail(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }

    public static boolean isValidName(String s) {
        return s != null && NAME.matcher(s).matches();
    }

    public static boolean isAlphaNum(String s) {
        return s != null && ALPHANUM.matcher(s).matches();
    }

    public static boolean isDigits(String s) {
        return s != null && DIGITS.matcher(s).matches();
    }

    public static boolean lengthBetween(String s, int min, int max) {
        if (s == null) return false;
        int l = s.length();
        return l >= min && l <= max;
    }
}
