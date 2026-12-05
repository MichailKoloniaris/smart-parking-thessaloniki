/**
 * Το module της εφαρμογής. Η JavaFX (από τη Java 11 και μετά) είναι ξεχωριστή βιβλιοθήκη,
 * οπότε εδώ δηλώνουμε ποια κομμάτια της χρειαζόμαστε.
 */
module gr.smartparking {
    requires javafx.controls;   // Button, Label, TextField, layouts...
    requires javafx.fxml;       // φόρτωση αρχείων .fxml (Scene Builder)

    // Το FXMLLoader δημιουργεί τους controllers με reflection,
    // γι' αυτό πρέπει να "ανοίξουμε" το πακέτο τους στο javafx.fxml.
    opens gr.smartparking.ui to javafx.fxml;
    opens gr.smartparking.model;
    opens gr.smartparking.data;   // για τα JUnit tests του WalletFile στο IntelliJ

    exports gr.smartparking;
}
