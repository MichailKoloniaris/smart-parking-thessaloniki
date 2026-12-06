package gr.smartparking.nav;

import gr.smartparking.App;
import gr.smartparking.ui.AddCardView;
import gr.smartparking.ui.Placeholders;
import gr.smartparking.ui.HistoryView;
import gr.smartparking.ui.SearchView;
import gr.smartparking.ui.SummaryView;
import gr.smartparking.ui.WalletView;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Switches screens inside the SAME window.
 *
 * Idea: there is one Scene whose root is a BorderPane.
 *   - center = the current screen (replaced on every goTo)
 *   - bottom = the bottom bar with the 3 buttons (Αναζήτηση / Ενεργή / Ιστορικό = Search / Active / History)
 *
 * From anywhere (e.g. from your controller) you write:
 *     Navigator.goTo(Screen.SUMMARY);
 */
public final class Navigator {

    public static final double WIDTH = 390;
    public static final double HEIGHT = 844;

    private static Navigator instance;

    private final BorderPane root = new BorderPane();
    private final HBox bottomBar = new HBox();
    private final Map<Screen, Button> tabButtons = new EnumMap<>(Screen.class);
    private Screen current;

    private Navigator() {
        bottomBar.getStyleClass().add("bottom-bar");
        bottomBar.setAlignment(Pos.CENTER);
        for (Screen screen : Screen.values()) {
            if (screen.tabLabel() == null) continue;
            Button tab = new Button(screen.tabLabel());
            tab.getStyleClass().add("tab-button");
            // Same width for all buttons, regardless of the text length
            // (otherwise the bold text of the selected tab shifts them slightly).
            tab.setMinWidth(0);
            tab.setPrefWidth(0);
            tab.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(tab, Priority.ALWAYS);
            tab.setOnAction(e -> goTo(screen));
            tabButtons.put(screen, tab);
            bottomBar.getChildren().add(tab);
        }
    }

    /** Called once from App. Builds the Scene and shows Search. */
    public static Scene createScene() {
        instance = new Navigator();
        Scene scene = new Scene(instance.root, WIDTH, HEIGHT);
        scene.getStylesheets().add(App.class.getResource("ui/app.css").toExternalForm());
        goTo(Screen.SEARCH);
        return scene;
    }

    /** Go to the given screen. The screen is rebuilt from scratch every time (fresh data). */
    public static void goTo(Screen screen) {
        instance.show(screen);
    }

    /** Which screen is currently shown. */
    public static Screen current() {
        return instance.current;
    }

    private void show(Screen screen) {
        current = screen;
        root.setCenter(build(screen));
        root.setBottom(screen.showsBottomBar() ? bottomBar : null);
        tabButtons.forEach((s, button) -> {
            button.getStyleClass().remove("selected");
            if (s == screen) button.getStyleClass().add("selected");
        });
    }

    /** Builds the content of each screen. The placeholder screens are being replaced step by step. */
    private Parent build(Screen screen) {
        if (screen.fxml() != null) {
            return loadFxml(screen);
        }
        return switch (screen) {
            case SEARCH -> SearchView.create();
            case SUMMARY -> SummaryView.create();
            case HISTORY -> HistoryView.create();
            case WALLET -> WalletView.create();
            case ADD_CARD -> AddCardView.create();
            default -> Placeholders.missing(screen, "");
        };
    }

    /**
     * Loads an .fxml from src/main/resources/gr/smartparking/ui/.
     * If it does not exist yet, shows a placeholder screen, so the app always runs.
     * If the FXML has an error, shows the error inside the window (and in full in the console).
     */
    private Parent loadFxml(Screen screen) {
        URL url = App.class.getResource("ui/" + screen.fxml());
        if (url == null) {
            return Placeholders.missing(screen, screen.fxml());
        }
        try {
            return FXMLLoader.load(url);
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            return Placeholders.error(screen, e);
        }
    }
}
