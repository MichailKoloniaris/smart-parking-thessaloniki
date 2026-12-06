package gr.smartparking.model;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * A saved payment card.
 *
 * As in real apps, we do NOT keep the full number or the CVV:
 * only the brand, the last 4 digits, the expiry date and the name. That is enough to display it
 * («Visa •••• 4242») and there is no risk if someone reads the save file.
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

    /** e.g. "Visa •••• 4242" */
    public String getLabel() {
        return brand.displayName() + " •••• " + last4;
    }

    /** e.g. "08/28" */
    public String getExpiryText() {
        return expiry.format(EXPIRY);
    }

    /** Same card = same brand, same last 4 digits and same expiry date. */
    public boolean sameAs(PaymentCard other) {
        return brand == other.brand && last4.equals(other.last4) && expiry.equals(other.expiry);
    }

    @Override
    public String toString() { return getLabel(); }
}
