/**
 * The application's module. Since Java 11, JavaFX is a separate library,
 * so here we declare which parts of it we need.
 */
module gr.smartparking {
    requires javafx.controls;   // Button, Label, TextField, layouts...
    requires javafx.fxml;       // loading .fxml files (Scene Builder)

    // FXMLLoader creates the controllers via reflection,
    // so their package has to be "opened" to javafx.fxml.
    opens gr.smartparking.ui to javafx.fxml;
    opens gr.smartparking.model;
    opens gr.smartparking.data;   // for the WalletFile JUnit tests in IntelliJ

    exports gr.smartparking;
}
