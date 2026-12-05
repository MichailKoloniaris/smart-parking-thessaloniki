package gr.smartparking.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Το πορτοφόλι του χρήστη: υπόλοιπο, αποθηκευμένες κάρτες και κινήσεις.
 * Όλα τα ποσά σε λεπτά (βλ. Money).
 *
 * Μετά από κάθε αλλαγή καλεί το onChange (το DataStore το βάζει να αποθηκεύει σε αρχείο),
 * ώστε το πορτοφόλι να μένει και μετά το κλείσιμο της εφαρμογής.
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

    /** Οι κινήσεις, η πιο πρόσφατη πρώτη. */
    public List<WalletTransaction> getTransactions() {
        List<WalletTransaction> list = new ArrayList<>(transactions);
        Collections.reverse(list);
        return list;
    }

    public void setOnChange(Runnable onChange) { this.onChange = onChange; }

    public boolean canPay(long cents) {
        return cents <= balanceCents;
    }

    /** Φόρτιση υπολοίπου (π.χ. με Apple Pay ή κάρτα). */
    public void topUp(long cents, String source, LocalDateTime time) {
        if (cents <= 0) throw new IllegalArgumentException(MSG_BAD_AMOUNT);
        balanceCents += cents;
        transactions.add(new WalletTransaction(time, cents, "Φόρτιση με " + source));
        onChange.run();
    }

    /** Πληρωμή από το υπόλοιπο. Ο έλεγχος γίνεται ΠΡΙΝ την αλλαγή, όπως στο ParkingSession.extend. */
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

    // --- Μόνο για τη φόρτωση από αρχείο (χωρίς onChange, δεν θέλουμε αποθήκευση την ώρα που διαβάζουμε) ---

    public void restore(long balanceCents, List<PaymentCard> cards, List<WalletTransaction> oldestFirst) {
        this.balanceCents = balanceCents;
        this.cards.clear();
        this.cards.addAll(cards);
        this.transactions.clear();
        this.transactions.addAll(oldestFirst);
    }

    /** Οι κινήσεις με τη σειρά που έγιναν (για την αποθήκευση). */
    public List<WalletTransaction> getTransactionsOldestFirst() {
        return Collections.unmodifiableList(transactions);
    }
}
