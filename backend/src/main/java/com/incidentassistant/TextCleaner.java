package com.incidentassistant;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Personal data chhipata hai aur aam shabdon ko ek jaisa karta hai. Error code aur part number nahi chhedta. */
final class TextCleaner {
    private static final Pattern GSTIN = Pattern.compile("\\b\\d{2}[A-Z]{5}\\d{4}[A-Z][0-9A-Z]Z[0-9A-Z]\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}");
    private static final Pattern VIN = Pattern.compile("\\b(?=[A-Z0-9]*\\d)(?=[A-Z0-9]*[A-Z])[A-HJ-NPR-Z0-9]{17}\\b", Pattern.CASE_INSENSITIVE);
    /** Space wala number sirf CAPITAL mein maana jaata hai, warna "on 22 dec 2026" bhi chhip jaata. */
    private static final Pattern VEHICLE = Pattern.compile("\\b(?:(?i:[A-Z]{2}-?\\d{1,2}-?[A-Z]{1,3}-?\\d{4})|[A-Z]{2} \\d{1,2} [A-Z]{1,3} \\d{4})\\b");
    private static final Pattern PHONE = Pattern.compile("(?<![\\w+])(?:\\+?91[\\s-]?)?[6-9]\\d{4}[\\s-]?\\d{5}(?!\\w)");
    private static final Pattern WORD = Pattern.compile("[a-z]+");

    private TextCleaner() {}

    static String mask(String text) {
        if (text == null) return null;
        String s = GSTIN.matcher(text.strip()).replaceAll("[GSTIN]");
        s = EMAIL.matcher(s).replaceAll("[EMAIL]");
        s = VIN.matcher(s).replaceAll("[VIN]");
        s = VEHICLE.matcher(s).replaceAll("[VEHICLE]");
        return PHONE.matcher(s).replaceAll("[PHONE]");
    }

    static String normalize(String text, Map<String, String> glossary) {
        return WORD.matcher(text.toLowerCase(Locale.ROOT))
            .replaceAll(m -> Matcher.quoteReplacement(glossary.getOrDefault(m.group(), m.group())));
    }

    /** Poore shabd milane ke liye: " err-200 on invoice " */
    static String flat(String text) {
        return " " + text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9-]+", " ").strip() + " ";
    }
}
