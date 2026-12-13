package littlefin.app;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import littlefin.core.GameLoop;
import littlefin.core.InputManager;
import littlefin.core.SceneManager;

public final class Main extends Application {
   private GameLoop loop;
   private littlefin.aquarium.AquariumApp aquarium;

   public void start(Stage stage) {
      Canvas canvas = new Canvas(1280.0, 800.0);
      StackPane root = new StackPane(new Node[]{canvas});
      root.setStyle("-fx-background-color: black;");
      Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
      double scale = Math.min(1.0, Math.min((bounds.getWidth() - 60.0) / 1280.0, (bounds.getHeight() - 80.0) / 800.0));
      Scene scene = new Scene(root, 1280.0 * scale, 800.0 * scale);
      Runnable resize = () -> {
         double s = Math.min(root.getWidth() / 1280.0, root.getHeight() / 800.0);
         canvas.setScaleX(s);
         canvas.setScaleY(s);
      };
      root.widthProperty().addListener((o, a, b) -> resize.run());
      root.heightProperty().addListener((o, a, b) -> resize.run());
      InputManager input = new InputManager(scene);
      SceneManager manager = new SceneManager(canvas.getGraphicsContext2D(), input);
      stage.setTitle("LittleFin — Pond");
      stage.setScene(scene);
      stage.setMinWidth(480.0);
      stage.setMinHeight(320.0);
      stage.focusedProperty().addListener((o, a, b) -> {
         if (!b) {
            input.clear();
         }
      });
      scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
         if (e.getCode() == KeyCode.F11) {
            stage.setFullScreen(!stage.isFullScreen());
            e.consume();
         }
      });
      stage.show();
      resize.run();
      root.requestFocus();
      this.loop = new GameLoop(manager, input);
      manager.setHomeAction(() -> javafx.application.Platform.runLater(() -> {
         if (aquarium != null) return;
         loop.stop();
         input.clear();
         double oldWidth = stage.getWidth(), oldHeight = stage.getHeight();
         double oldX = stage.getX(), oldY = stage.getY();
         double oldMinWidth = stage.getMinWidth(), oldMinHeight = stage.getMinHeight();
         String oldTitle = stage.getTitle();
         var oldClose = stage.getOnCloseRequest();
         Runnable back = () -> {
            if (aquarium == null) return;
            aquarium.closeAquarium();
            aquarium = null;
            stage.setScene(scene);
            stage.setTitle(oldTitle);
            stage.setMinWidth(oldMinWidth);
            stage.setMinHeight(oldMinHeight);
            stage.setWidth(oldWidth); stage.setHeight(oldHeight);
            stage.setX(oldX); stage.setY(oldY);
            stage.setOnCloseRequest(oldClose);
            input.clear(); resize.run(); root.requestFocus(); loop.start();
         };
         try {
            aquarium = new littlefin.aquarium.AquariumApp();
            aquarium.setReturnToBoat(back);
            aquarium.start(stage);
         } catch (Exception ex) {
            ex.printStackTrace();
            if (aquarium != null) back.run(); else loop.start();
         }
      }));
      this.loop.start();
   }

   public void stop() {
      if (aquarium != null) aquarium.closeAquarium();
      if (this.loop != null) {
         this.loop.stop();
      }
   }

   public static void main(String[] args) {
      launch(args);
   }
}
