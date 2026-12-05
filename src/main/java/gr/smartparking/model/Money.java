package gr.smartparking.model;

import java.util.Locale;

/**
 * Τα χρήματα του πορτοφολιού κρατιούνται σε λεπτά (long), όχι σε double,
 * ώστε 0,10 + 0,20 να κάνει ακριβώς 0,30 (με double βγαίνει 0,30000000000000004).
 */
public final class Money {

    private static final Locale GREEK = Locale.forLanguageTag("el");

    private Money() { }

    /** 1.70 € -> 170 λεπτά */
    public static long toCents(double euros) {
        return Math.round(euros * 100);
    }

    /** 1250 -> "12,50€" */
    public static String format(long cents) {
        return String.format(GREEK, "%.2f€", cents / 100.0);
    }

    /** 500 -> "+5,00€", -340 -> "−3,40€" (για τις κινήσεις) */
    public static String formatSigned(long cents) {
        return (cents >= 0 ? "+" : "−") + format(Math.abs(cents));
    }
}
