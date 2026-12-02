package gr.smartparking.model;

import java.time.LocalDateTime;

/**
 * Μια στάθμευση: ποια ζώνη, ποια πινακίδα, πόσες ώρες, από πότε.
 *
 * Κανόνες (από την ανάλυση):
 *   - κόστος = ώρες × τιμή ζώνης
 *   - παράταση επιτρέπεται μόνο αν η συνολική διάρκεια δεν ξεπερνά το όριο της ζώνης
 *   - όταν ο χρήστης πατά «Λήξη», η στάθμευση σταματά να είναι ενεργή
 */
public class ParkingSession {

    // Δεν αλλάζουν ποτέ μετά τη δημιουργία.
    private final Zone zone;
    private final String plate;
    private final LocalDateTime start;

    // Αλλάζουν: οι ώρες με την παράταση, το active με τη λήξη.
    private int hours;
    private boolean active;

    public ParkingSession(Zone zone, String plate, int hours, LocalDateTime start) {
        this.zone = zone;
        this.plate = plate;
        this.hours = hours;
        this.start = start;
        this.active = true;   // μια νέα στάθμευση ξεκινά ενεργή
    }

    public Zone getZone() { return zone; }
    public String getPlate() { return plate; }
    public int getHours() { return hours; }
    public LocalDateTime getStart() { return start; }

    /** Πότε λήγει. Το LocalDateTime είναι immutable: plusHours επιστρέφει νέο αντικείμενο. */
    public LocalDateTime getEnd() {
        return start.plusHours(hours);
    }

    /** Συνολικό κόστος σε €. */
    public double getCost() {
        return hours * zone.getPricePerHour();
    }

    /** true αν μετά την παράταση δεν ξεπερνάμε το όριο της ζώνης (ίσο επιτρέπεται). */
    public boolean canExtend(int extraHours) {
        return extraHours > 0 && hours + extraHours <= zone.getMaxHours();
    }

    /**
     * Προσθέτει ώρες. Ο έλεγχος γίνεται ΠΡΙΝ την αλλαγή, ώστε μια αποτυχημένη
     * παράταση να μην αφήνει τη στάθμευση μισο-αλλαγμένη.
     */
    public void extend(int extraHours) {
        if (!canExtend(extraHours)) {
            throw new IllegalStateException(
                    "Το όριο της ζώνης είναι " + zone.getMaxHours() + " ώρες.");
        }
        hours += extraHours;
    }

    /** Ο χρήστης πάτησε «Λήξη». */
    public void end() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }
}
