package littlefin.app;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ContentDisplay;
import javafx.scene.image.ImageView;
import javafx.scene.Cursor;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import littlefin.graphics.Assets;

/** Builds the title menu and its action buttons. */
public final class TitleScreen extends StackPane {
    /**
     * Creates a title screen with the supplied configuration.
     *
     * @param stage JavaFX stage hosting the interface
     * @param resume resume used by the operation
     * @param newGame new game used by the operation
     */
    public TitleScreen(Stage stage, Runnable resume, Runnable newGame) {
        setStyle("-fx-background-color: linear-gradient(to bottom, #b4d5dc, #eee0bd, #79b3bd);");
        Pane scenery = new Pane();
        scenery.setMouseTransparent(true);
        for (String layer : new String[]{"01_sky", "02_mountains", "03_forest_far", "04_shore", "05_water"}) {
            var image = Assets.image("environments/pond/surface/" + layer + ".png");
            if (image == null) continue;
            ImageView v = new ImageView(image);
            v.setSmooth(false);
            v.setPreserveRatio(false);
            // Fill the title viewport using the center of the panorama.
            v.fitHeightProperty().bind(heightProperty());
            v.fitWidthProperty().bind(heightProperty().multiply(image.getWidth() / image.getHeight()));
            v.layoutXProperty().bind(widthProperty().subtract(v.fitWidthProperty()).divide(2));
            scenery.getChildren().add(v);
        }
        var clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(widthProperty()); clip.heightProperty().bind(heightProperty());
        scenery.setClip(clip);
        Label title = new Label("LittleFin");
        title.setStyle("-fx-font-family: monospace; -fx-font-weight: bold; -fx-font-size: 54px; -fx-text-fill: #365e55;");
        var logo = Assets.image("ui/title/logo.png");
        if (logo != null) {
            ImageView logoView = new ImageView(logo);
            logoView.setPreserveRatio(true);
            logoView.setSmooth(false);
            logoView.fitWidthProperty().bind(javafx.beans.binding.Bindings.min(widthProperty().multiply(0.60), heightProperty().multiply(0.95)));
            title.setGraphic(logoView);
            title.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        }
        Button cont = button("Continue", "continue.png");
        cont.setDisable(!GameSave.exists());
        cont.setOnAction(e -> resume.run());
        Button fresh = button("New Game", "new_game.png");
        fresh.setOnAction(e -> {
            if (GameSave.exists()) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Start a new game? Your previous save will be backed up and reset.", ButtonType.OK, ButtonType.CANCEL);
                confirm.initOwner(stage);
                if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
            }
            newGame.run();
        });
        Button exit = button("Exit", "exit.png"); exit.setOnAction(e -> stage.close());
        VBox menu = new VBox(10, title, cont, fresh, exit);
        menu.setAlignment(Pos.CENTER);
        menu.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        menu.spacingProperty().bind(heightProperty().multiply(0.012));
        getChildren().addAll(scenery, menu);
    }

    /**
     * Creates a button that invokes the supplied action.
     *
     * @param text text used by the operation
     * @param file file used by the operation
     * @return the button result
     */
    private Button button(String text, String file) {
        Button b = new Button(text);
        b.setAccessibleText(text);
        var image = Assets.image("ui/title/" + file);
        if (image == null) {
            b.setStyle("-fx-background-color: #f6efd8; -fx-font-size: 18px;");
            return b;
        }
        ImageView view = new ImageView(image);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        view.fitWidthProperty().bind(javafx.beans.binding.Bindings.min(widthProperty().multiply(0.32), heightProperty().multiply(0.44)));
        b.setGraphic(view);
        b.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        b.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-border-color: transparent; -fx-background-insets: 0;");
        b.setCursor(Cursor.HAND);
        b.hoverProperty().addListener((obs, old, hover) -> {
            double scale = hover && !b.isDisabled() ? 1.045 : 1.0;
            view.setScaleX(scale); view.setScaleY(scale);
        });
        b.pressedProperty().addListener((obs, old, pressed) -> {
            double scale = pressed ? 0.96 : (b.isHover() && !b.isDisabled() ? 1.045 : 1.0);
            view.setScaleX(scale); view.setScaleY(scale);
        });
        b.focusedProperty().addListener((obs, old, focused) ->
            view.setEffect(focused && !b.isDisabled() ? new javafx.scene.effect.DropShadow(9, Color.web("#fff0ba")) : null));
        return b;
    }
}
