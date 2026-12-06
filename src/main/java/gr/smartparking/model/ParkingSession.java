package gr.smartparking.model;

import java.time.LocalDateTime;

/**
 * A parking session: which zone, which plate, how many hours, since when.
 *
 * Rules (from the analysis):
 *   - cost = hours × zone price
 *   - an extension is allowed only if the total duration does not exceed the zone's limit
 *   - when the user taps «Λήξη» (End), the session is no longer active
 */
public class ParkingSession {

    // Never change after creation.
    private final Zone zone;
    private final String plate;
    private final LocalDateTime start;

    // These change: hours on extension, active when the session ends.
    private int hours;
    private boolean active;

    public ParkingSession(Zone zone, String plate, int hours, LocalDateTime start) {
        this.zone = zone;
        this.plate = plate;
        this.hours = hours;
        this.start = start;
        this.active = true;   // a new session starts out active
    }

    public Zone getZone() { return zone; }
    public String getPlate() { return plate; }
    public int getHours() { return hours; }
    public LocalDateTime getStart() { return start; }

    /** When it expires. LocalDateTime is immutable: plusHours returns a new object. */
    public LocalDateTime getEnd() {
        return start.plusHours(hours);
    }

    /** Total cost in €. */
    public double getCost() {
        return hours * zone.getPricePerHour();
    }

    /** true if after the extension we do not exceed the zone's limit (equal is allowed). */
    public boolean canExtend(int extraHours) {
        return extraHours > 0 && hours + extraHours <= zone.getMaxHours();
    }

    /**
     * Adds hours. The check happens BEFORE the change, so that a failed
     * extension does not leave the session half-modified.
     */
    public void extend(int extraHours) {
        if (!canExtend(extraHours)) {
            throw new IllegalStateException(
                    "Το όριο της ζώνης είναι " + zone.getMaxHours() + " ώρες.");
        }
        hours += extraHours;
    }

    /** The user tapped «Λήξη» (End). */
    public void end() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }
}
