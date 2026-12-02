package gr.smartparking.model;
import java.util.Locale;

public class Zone {

    private final String id;
    private final String name;
    private final int walkMinutes;
    private final int maxHours;
    private final double pricePerHour;
    private final boolean disabledSpots;
    private final boolean evCharging;

    public Zone(String id, String name, int walkMinutes, int maxHours, double pricePerHour, boolean disabledSpots, boolean evCharging) {
        this.id = id;
        this.name = name;
        this.walkMinutes = walkMinutes;
        this.maxHours = maxHours;
        this.pricePerHour = pricePerHour;
        this.disabledSpots = disabledSpots;
        this.evCharging = evCharging;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getWalkMinutes() {
        return walkMinutes;
    }

    public int getMaxHours() {
        return maxHours;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }

    public boolean hasDisabledSpots() {
        return disabledSpots;
    }

    public boolean hasEvCharging() {
        return evCharging;
    }

    public String describe() {
        return String.format(Locale.forLanguageTag("el"),
                "Έως %d ώρες · %.2f€/ώρα",
                maxHours, pricePerHour);
    }
}
