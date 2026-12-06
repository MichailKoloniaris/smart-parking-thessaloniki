package gr.smartparking.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The user's wallet: balance, saved cards and transactions.
 * All amounts are in cents (see Money).
 *
 * After every change it calls onChange (DataStore sets it to save to a file),
 * so the wallet persists after the app is closed.
 */
public class Wallet {

    public static final String MSG_NOT_ENOUGH = "Το υπόλοιπο δεν φτάνει: λείπουν %s.";
    public static final String MSG_DUPLICATE_CARD = "Αυτή η κάρτα είναι ήδη αποθηκευμένη.";
    public static final String MSG_BAD_AMOUNT = "Το ποσό πρέπει να είναι μεγαλύτερο από 0.";

    private long balanceCents;
    private final List<PaymentCard> cards = new ArrayList<>();
    private final List<WalletTransaction> transactions = new ArrayList<>();
    private Runnable onChange = () -> { };

    public long getBalanceCents() { return balanceCents; }
    public List<PaymentCard> getCards() { return Collections.unmodifiableList(cards); }

    /** The transactions, most recent first. */
    public List<WalletTransaction> getTransactions() {
        List<WalletTransaction> list = new ArrayList<>(transactions);
        Collections.reverse(list);
        return list;
    }

    public void setOnChange(Runnable onChange) { this.onChange = onChange; }

    public boolean canPay(long cents) {
        return cents <= balanceCents;
    }

    /** Balance top-up (e.g. with Apple Pay or a card). */
    public void topUp(long cents, String source, LocalDateTime time) {
        if (cents <= 0) throw new IllegalArgumentException(MSG_BAD_AMOUNT);
        balanceCents += cents;
        transactions.add(new WalletTransaction(time, cents, "Φόρτιση με " + source));
        onChange.run();
    }

    /** Payment from the balance. The check happens BEFORE the change, as in ParkingSession.extend. */
    public void pay(long cents, String description, LocalDateTime time) {
        if (cents <= 0) throw new IllegalArgumentException(MSG_BAD_AMOUNT);
        if (!canPay(cents)) {
            throw new IllegalStateException(String.format(MSG_NOT_ENOUGH, Money.format(cents - balanceCents)));
        }
        balanceCents -= cents;
        transactions.add(new WalletTransaction(time, -cents, description));
        onChange.run();
    }

    public void addCard(PaymentCard card) {
        for (PaymentCard c : cards) {
            if (c.sameAs(card)) throw new IllegalStateException(MSG_DUPLICATE_CARD);
        }
        cards.add(card);
        onChange.run();
    }

    public void removeCard(PaymentCard card) {
        if (cards.remove(card)) onChange.run();
    }

    // --- Only for loading from the file (no onChange, we don't want to save while reading) ---

    public void restore(long balanceCents, List<PaymentCard> cards, List<WalletTransaction> oldestFirst) {
        this.balanceCents = balanceCents;
        this.cards.clear();
        this.cards.addAll(cards);
        this.transactions.clear();
        this.transactions.addAll(oldestFirst);
    }

    /** The transactions in the order they happened (for saving). */
    public List<WalletTransaction> getTransactionsOldestFirst() {
        return Collections.unmodifiableList(transactions);
    }
}
