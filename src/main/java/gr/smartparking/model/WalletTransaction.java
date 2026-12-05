package gr.smartparking.model;

import java.time.LocalDateTime;

/** Μια κίνηση του υπολοίπου: φόρτιση (θετικό ποσό) ή πληρωμή (αρνητικό ποσό). */
public final class WalletTransaction {

    private final LocalDateTime time;
    private final long cents;
    private final String description;

    public WalletTransaction(LocalDateTime time, long cents, String description) {
        this.time = time;
        this.cents = cents;
        this.description = description;
    }

    public LocalDateTime getTime() { return time; }
    public long getCents() { return cents; }
    public String getDescription() { return description; }
}
