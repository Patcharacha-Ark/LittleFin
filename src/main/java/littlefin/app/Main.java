
package littlefin.app;
import littlefin.audio.SoundManager;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import littlefin.aquarium.AquariumApp;
import littlefin.core.GameLoop;
import littlefin.core.InputManager;
import littlefin.core.SceneManager;

/** Starts and coordinates the JavaFX application lifecycle. */
public final class Main extends Application {

    /** Loop used by this main. */
    private GameLoop loop;
    /** Manager used by this main. */
    private SceneManager manager;
    /** Whether started is active or enabled. */
    private boolean started;
    /** Autosave used by this main. */
    private javafx.animation.Timeline autosave;
    /** Aquarium used by this main. */
    private AquariumApp aquarium;
    /** Whether transitioning is active or enabled. */
    private boolean transitioning;
    /** Transition used by this main. */
    private FadeTransition transition;

    /**
     * Initializes and displays the application or starts the requested operation.
     *
     * @param stage JavaFX stage hosting the interface
     */
    @Override
    public void start(Stage stage) {
        SoundManager.loadAll();

        Canvas canvas = new Canvas(1280, 800);

        StackPane gameRoot = new StackPane(canvas);
        gameRoot.setFocusTraversable(true);
        gameRoot.setStyle("-fx-background-color: black;");

        StackPane content = new StackPane(gameRoot);

        Region curtain = new Region();
        curtain.setStyle("-fx-background-color: black;");
        curtain.setOpacity(0);
        curtain.setVisible(false);

        StackPane host = new StackPane(content, curtain);
        host.setStyle("-fx-background-color: black;");

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();

        double scale = Math.min(
                1,
                Math.min(
                        (bounds.getWidth() - 60) / 1280,
                        (bounds.getHeight() - 80) / 800
                )
        );

        Scene scene = new Scene(host, 1280 * scale, 800 * scale);

        Runnable resize = () -> {
            double s = Math.min(
                    gameRoot.getWidth() / 1280,
                    gameRoot.getHeight() / 800
            );

            canvas.setScaleX(s);
            canvas.setScaleY(s);
        };

        gameRoot.widthProperty().addListener((o, a, b) -> resize.run());
        gameRoot.heightProperty().addListener((o, a, b) -> resize.run());

        InputManager input = new InputManager(gameRoot, canvas);

        manager = new SceneManager(canvas.getGraphicsContext2D(), input);
        loop = new GameLoop(manager, input);

        stage.setTitle("LittleFin");
        stage.setScene(scene);
        stage.setMinWidth(480);
        stage.setMinHeight(320);

        stage.focusedProperty().addListener((o, a, b) -> {
            if (!b) {
                input.clear();

                if (aquarium != null) {
                    aquarium.clearMovement();
                }
            }
        });

        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (transitioning) {
                e.consume();
                return;
            }

            if (e.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
                e.consume();
            }
        });

        Runnable restoreBoat = () -> {

            SoundManager.stop("tank");

            if (aquarium != null) {
                aquarium.closeAquarium();
                aquarium = null;
            }

            content.getChildren().setAll(gameRoot);

            host.applyCss();
            host.layout();

            resize.run();
            input.clear();
            gameRoot.requestFocus();

            // Restore ambience for the current surface location.
            manager.startSurfaceAmbience();

            loop.start();
        };

        Runnable back = () -> {
            if (aquarium == null || transitioning) {
                return;
            }

            aquarium.clearMovement();
            fade(curtain, restoreBoat);
        };

        manager.setHomeAction(() ->
                Platform.runLater(() -> {

                    if (aquarium != null || transitioning) {
                        return;
                    }

                    input.clear();

                    fade(curtain, () -> {

                        loop.stop();
                        input.clear();

                        try {
                            aquarium = new AquariumApp();

                            // Use BoatBox at home.
                            // CatchBox remains separate for underwater catches.
                            aquarium.setCatchBox(manager.boatBox());

                            aquarium.setReturnToBoat(back);

                            Region view = aquarium.createEmbeddedView(stage);

                            SoundManager.stop("pond");
                            SoundManager.stop("river");
                            SoundManager.stop("sea");

                            SoundManager.loop("tank");

                            content.getChildren().setAll(view);

                            host.applyCss();
                            host.layout();

                            view.requestFocus();

                        } catch (RuntimeException ex) {
                            ex.printStackTrace();
                            restoreBoat.run();
                        }
                    });
                })
        );

        Runnable begin = () -> {

            started = true;

            fade(curtain, () -> {

                content.getChildren().setAll(gameRoot);

                host.applyCss();
                host.layout();

                resize.run();
                input.clear();
                gameRoot.requestFocus();

                loop.start();

                saveProgress();

                autosave = new javafx.animation.Timeline(
                        new javafx.animation.KeyFrame(
                                Duration.seconds(15),
                                e -> saveProgress()
                        )
                );

                autosave.setCycleCount(
                        javafx.animation.Animation.INDEFINITE
                );

                autosave.play();
            });
        };

        content.getChildren().setAll(
                new TitleScreen(
                        stage,
                        () -> {
                            try {
                                if (GameSave.hasProgress()) {

                                    var progress = GameSave.load();

                                    new SceneManager(
                                            canvas.getGraphicsContext2D(),
                                            input
                                    ).loadProgress(progress);

                                    manager.loadProgress(progress);
                                }

                                begin.run();

                            } catch (Exception ex) {
                                new javafx.scene.control.Alert(
                                        javafx.scene.control.Alert.AlertType.ERROR,
                                        "Could not load save: " + ex.getMessage()
                                ).showAndWait();
                            }
                        },
                        () -> {
                            try {
                                GameSave.backupAndReset();
                                begin.run();

                            } catch (Exception ex) {
                                new javafx.scene.control.Alert(
                                        javafx.scene.control.Alert.AlertType.ERROR,
                                        "Could not start new game: " + ex.getMessage()
                                ).showAndWait();
                            }
                        }
                )
        );

        stage.show();
    }

    /**
     * Runs the fade transition for the supplied action.
     *
     * @param curtain curtain used by the operation
     * @param switchView switch view used by the operation
     */
    private void fade(Region curtain, Runnable switchView) {

        if (transitioning) {
            return;
        }

        transitioning = true;

        curtain.setVisible(true);
        curtain.setOpacity(0);

        transition = new FadeTransition(
                Duration.millis(180),
                curtain
        );

        transition.setToValue(1);

        transition.setOnFinished(e -> {

            try {
                switchView.run();

            } finally {

                transition = new FadeTransition(
                        Duration.millis(180),
                        curtain
                );

                transition.setToValue(0);

                transition.setOnFinished(done -> {
                    curtain.setVisible(false);
                    transitioning = false;
                });

                transition.play();
            }
        });

        transition.play();
    }

    /** Stops the active operation and releases its associated resources. */
    @Override
    public void stop() {

        if (autosave != null) {
            autosave.stop();
        }

        if (started) {
            saveProgress();
        }

        if (transition != null) {
            transition.stop();
        }

        if (loop != null) {
            loop.stop();
        }

        if (aquarium != null) {
            aquarium.closeAquarium();
        }
        SoundManager.stopAll();
    }

    /** Stores or collects the current game progress. */
    private void saveProgress() {

        if (!started) {
            return;
        }

        try {
            GameSave.save(manager.saveProgress());

        } catch (java.io.IOException ex) {
            System.err.println("Save failed: " + ex.getMessage());
        }
    }

    /**
     * Launches the application from the command line.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
