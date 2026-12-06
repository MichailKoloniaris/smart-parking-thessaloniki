package gr.smartparking.model;

/**
 * The payment method the user picks (in Booking or when topping up the balance):
 * the in-app balance, a saved card or Apple Pay (simulated).
 */
public final class PaymentMethod {

    public enum Kind { BALANCE, CARD, APPLE_PAY }

    private final Kind kind;
    private final PaymentCard card;   // only for Kind.CARD

    private PaymentMethod(Kind kind, PaymentCard card) {
        this.kind = kind;
        this.card = card;
    }

    public static PaymentMethod balance() { return new PaymentMethod(Kind.BALANCE, null); }
    public static PaymentMethod applePay() { return new PaymentMethod(Kind.APPLE_PAY, null); }
    public static PaymentMethod card(PaymentCard card) { return new PaymentMethod(Kind.CARD, card); }

    public Kind getKind() { return kind; }
    public PaymentCard getCard() { return card; }

    public String getLabel() {
        return switch (kind) {
            case BALANCE -> "Υπόλοιπο λογαριασμού";
            case APPLE_PAY -> "Apple Pay";
            case CARD -> card.getLabel();
        };
    }

    @Override
    public String toString() { return getLabel(); }
}
