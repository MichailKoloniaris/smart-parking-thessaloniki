package gr.smartparking.model;

import java.time.LocalDateTime;

/**
 * ΔΙΚΟ ΣΟΥ ΚΟΜΜΑΤΙ (Τετάρτη 2/12).
 *
 * Μια στάθμευση: ποια ζώνη, ποια πινακίδα, πόσες ώρες, από πότε.
 * Κανόνες (από την ανάλυση):
 *   - κόστος = ώρες × τιμή ζώνης
 *   - παράταση επιτρέπεται μόνο αν η συνολική διάρκεια δεν ξεπερνά το όριο της ζώνης (getMaxHours)
 *   - όταν ο χρήστης πατά «Λήξη», η στάθμευση σταματά να είναι ενεργή
 * Τρέξε το ParkingSessionTest μέχρι να βγει πράσινο.
 */
public class ParkingSession {

    // TODO 1: πεδία. Ποια αλλάζουν μετά τη δημιουργία (άρα ΔΕΝ είναι final);

    public ParkingSession(Zone zone, String plate, int hours, LocalDateTime start) {
        // TODO 2
    }

    public Zone getZone() { return null; }            // TODO 3
    public String getPlate() { return null; }         // TODO 3
    public int getHours() { return 0; }               // TODO 3: συνολικές ώρες, μαζί με τις παρατάσεις
    public LocalDateTime getStart() { return null; }  // TODO 3

    /** TODO 4: πότε λήγει (έναρξη + ώρες). */
    public LocalDateTime getEnd() {
        return null;
    }

    /** TODO 5: συνολικό κόστος σε €. */
    public double getCost() {
        return 0;
    }

    /** TODO 6: true αν μετά από παράταση extraHours ώρες δεν ξεπερνάμε το όριο της ζώνης. */
    public boolean canExtend(int extraHours) {
        return false;
    }

    /**
     * TODO 7: πρόσθεσε extraHours ώρες.
     * Αν δεν επιτρέπεται (δες canExtend), πέτα IllegalStateException με μήνυμα για τον χρήστη,
     * π.χ. "Το όριο της ζώνης είναι 3 ώρες."
     */
    public void extend(int extraHours) {
    }

    /** TODO 8: τερμάτισε τη στάθμευση (ο χρήστης πάτησε «Λήξη»). */
    public void end() {
    }

    /** TODO 9: true μέχρι να κληθεί η end(). */
    public boolean isActive() {
        return false;
    }
}
