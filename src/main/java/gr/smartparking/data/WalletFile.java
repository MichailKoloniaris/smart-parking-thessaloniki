package gr.smartparking.data;

import gr.smartparking.model.CardBrand;
import gr.smartparking.model.PaymentCard;
import gr.smartparking.model.Wallet;
import gr.smartparking.model.WalletTransaction;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Αποθηκεύει το πορτοφόλι σε αρχείο κειμένου στον φάκελο του χρήστη του υπολογιστή:
 *     ~/.smartparking/wallet.tsv   (Windows: C:\Users\όνομα\.smartparking\wallet.tsv)
 * Κάθε χρήστης του υπολογιστή έχει δικό του αρχείο, άρα και δικό του υπόλοιπο και κάρτες.
 *
 * Μία εγγραφή ανά γραμμή, πεδία χωρισμένα με TAB:
 *     balance   1250
 *     card      VISA   4242   2028-08   N. PAPADOPOULOS
 *     tx        2026-12-05T16:00   500   Φόρτιση με Apple Pay
 * Δεν αποθηκεύεται ποτέ ολόκληρος ο αριθμός κάρτας ούτε το CVV (βλ. PaymentCard).
 */
public final class WalletFile {

    private static final String SEP = "\t";

    private final Path path;

    public WalletFile(Path path) {
        this.path = path;
    }

    /** Το προεπιλεγμένο αρχείο στον φάκελο του χρήστη. */
    public static WalletFile inUserHome() {
        return new WalletFile(Path.of(System.getProperty("user.home"), ".smartparking", "wallet.tsv"));
    }

    public boolean exists() {
        return Files.exists(path);
    }

    /** Γεμίζει το wallet από το αρχείο. Επιστρέφει false αν το αρχείο δεν υπάρχει ή δεν διαβάστηκε. */
    public boolean loadInto(Wallet wallet) {
        if (!exists()) return false;
        try {
            long balance = 0;
            List<PaymentCard> cards = new ArrayList<>();
            List<WalletTransaction> transactions = new ArrayList<>();
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String[] f = line.split(SEP, -1);
                switch (f[0]) {
                    case "balance" -> balance = Long.parseLong(f[1]);
                    case "card" -> cards.add(new PaymentCard(CardBrand.valueOf(f[1]), f[2],
                            YearMonth.parse(f[3]), f[4]));
                    case "tx" -> transactions.add(new WalletTransaction(LocalDateTime.parse(f[1]),
                            Long.parseLong(f[2]), f[3]));
                    default -> { }   // άγνωστη ή κενή γραμμή: την προσπερνάμε
                }
            }
            wallet.restore(balance, cards, transactions);
            return true;
        } catch (IOException | RuntimeException e) {
            // Χαλασμένο αρχείο: η εφαρμογή συνεχίζει με νέο πορτοφόλι αντί να κρασάρει.
            System.err.println("Δεν διαβάστηκε το " + path + ": " + e);
            return false;
        }
    }

    public void save(Wallet wallet) {
        List<String> lines = new ArrayList<>();
        lines.add("balance" + SEP + wallet.getBalanceCents());
        for (PaymentCard c : wallet.getCards()) {
            lines.add(String.join(SEP, "card", c.getBrand().name(), c.getLast4(),
                    c.getExpiry().toString(), clean(c.getHolder())));
        }
        for (WalletTransaction t : wallet.getTransactionsOldestFirst()) {
            lines.add(String.join(SEP, "tx", t.getTime().withNano(0).toString(),
                    Long.toString(t.getCents()), clean(t.getDescription())));
        }
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Δεν αποθηκεύτηκε το πορτοφόλι στο " + path + ": " + e);
        }
    }

    /** Ένα TAB ή νέα γραμμή μέσα σε κείμενο θα χάλαγε τη μορφή του αρχείου. */
    private static String clean(String s) {
        return s.replaceAll("[\\t\\r\\n]", " ");
    }
}
