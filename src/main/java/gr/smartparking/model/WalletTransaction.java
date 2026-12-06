package gr.smartparking.model;

import java.time.LocalDateTime;

/** A balance transaction: top-up (positive amount) or payment (negative amount). */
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
