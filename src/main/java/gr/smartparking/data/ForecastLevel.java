package gr.smartparking.data;

/**
 * Three forecast levels, as on the Figma cards.
 * Colour is not the only cue: each level also has text (accessibility).
 */
public enum ForecastLevel {
    HIGH("Υψηλή πιθανότητα να βρεις θέση", "forecast-high"),
    MEDIUM("Μέτρια πιθανότητα να βρεις θέση", "forecast-medium"),
    LOW("Χαμηλή πιθανότητα να βρεις θέση", "forecast-low");

    private final String text;
    private final String styleClass;

    ForecastLevel(String text, String styleClass) {
        this.text = text;
        this.styleClass = styleClass;
    }

    public String text() { return text; }
    public String styleClass() { return styleClass; }

    /** 60% and above = High, 35-59% = Medium, below 35% = Low. */
    public static ForecastLevel of(int percent) {
        if (percent >= 60) return HIGH;
        if (percent >= 35) return MEDIUM;
        return LOW;
    }
}
