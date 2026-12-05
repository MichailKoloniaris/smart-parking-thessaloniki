package gr.smartparking.model;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * Μια αποθηκευμένη κάρτα πληρωμής.
 *
 * Όπως στις πραγματικές εφαρμογές, ΔΕΝ κρατάμε ολόκληρο τον αριθμό ούτε το CVV:
 * μόνο το είδος, τα 4 τελευταία ψηφία, τη λήξη και το όνομα. Αρκούν για να τη δείξουμε
 * («Visa •••• 4242») και δεν υπάρχει κίνδυνος αν κάποιος διαβάσει το αρχείο αποθήκευσης.
 */
public final class PaymentCard {

    private static final DateTimeFormatter EXPIRY = DateTimeFormatter.ofPattern("MM/yy");

    private final CardBrand brand;
    private final String last4;
    private final YearMonth expiry;
    private final String holder;

    public PaymentCard(CardBrand brand, String last4, YearMonth expiry, String holder) {
        this.brand = brand;
        this.last4 = last4;
        this.expiry = expiry;
        this.holder = holder;
    }

    public CardBrand getBrand() { return brand; }
    public String getLast4() { return last4; }
    public YearMonth getExpiry() { return expiry; }
    public String getHolder() { return holder; }

    /** π.χ. "Visa •••• 4242" */
    public String getLabel() {
        return brand.displayName() + " •••• " + last4;
    }

    /** π.χ. "08/28" */
    public String getExpiryText() {
        return expiry.format(EXPIRY);
    }

    /** Ίδια κάρτα = ίδιο είδος, ίδια 4 τελευταία ψηφία και ίδια λήξη. */
    public boolean sameAs(PaymentCard other) {
        return brand == other.brand && last4.equals(other.last4) && expiry.equals(other.expiry);
    }

    @Override
    public String toString() { return getLabel(); }
}
