package com.incidentassistant.text;

import java.util.regex.Pattern;

/** Personal data chhipata hai. Error code aur part number nahi chhedta. */
public final class PersonalData {
    private static final Pattern GSTIN =
        Pattern.compile("\\b\\d{2}[A-Z]{5}\\d{4}[A-Z][0-9A-Z]Z[0-9A-Z]\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}");
    private static final Pattern VIN =
        Pattern.compile("\\b(?=[A-Z0-9]*\\d)(?=[A-Z0-9]*[A-Z])[A-HJ-NPR-Z0-9]{17}\\b", Pattern.CASE_INSENSITIVE);
    /** Space wala number sirf CAPITAL mein maana jaata hai, warna "on 22 dec 2026" bhi chhip jaata. */
    private static final Pattern VEHICLE = Pattern.compile(
        "\\b(?:(?i:[A-Z]{2}-?\\d{1,2}-?[A-Z]{1,3}-?\\d{4})|[A-Z]{2} \\d{1,2} [A-Z]{1,3} \\d{4})\\b");
    private static final Pattern PHONE = Pattern.compile("(?<![\\w+])(?:\\+?91[\\s-]?)?[6-9]\\d{4}[\\s-]?\\d{5}(?!\\w)");

    private PersonalData() {}

    public static String mask(String text) {
        if (text == null) return null;
        String masked = GSTIN.matcher(text.strip()).replaceAll("[GSTIN]");
        masked = EMAIL.matcher(masked).replaceAll("[EMAIL]");
        masked = VIN.matcher(masked).replaceAll("[VIN]");
        masked = VEHICLE.matcher(masked).replaceAll("[VEHICLE]");
        return PHONE.matcher(masked).replaceAll("[PHONE]");
    }
}
