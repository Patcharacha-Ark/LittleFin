package littlefin.core;

import java.util.EnumSet;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;

/** Tracks keyboard and mouse input and exposes per-frame input state. */
public final class InputManager {
   /** Keys currently held down. */
   private final EnumSet<KeyCode> held = EnumSet.noneOf(KeyCode.class);
   /** Keys pressed during the current frame. */
   private final EnumSet<KeyCode> pressed = EnumSet.noneOf(KeyCode.class);
   /** Most recent mouse horizontal coordinate. */
   private double mouseX;
   /** Most recent mouse vertical coordinate. */
   private double mouseY;
   /** Whether a mouse click is pending. */
   private boolean mouseClicked;

   /**
    * Creates an input manager with the supplied configuration.
    *
    * @param scene scene used by the operation
    */
   public InputManager(Scene scene) {
      this(scene, null);
   }

   /**
    * Creates an input manager with the supplied configuration.
    *
    * @param scene scene used by the operation
    * @param canvas canvas used by the operation
    */
   public InputManager(Scene scene, Canvas canvas) {
      this(scene.getRoot(), canvas);
   }

   /**
    * Creates an input manager with the supplied configuration.
    *
    * @param target target used by the operation
    * @param canvas canvas used by the operation
    */
   public InputManager(javafx.scene.Node target, Canvas canvas) {
      target.setOnKeyPressed(e -> {
         if (this.held.add(e.getCode())) {
            this.pressed.add(e.getCode());
         }

         e.consume();
      });
      target.setOnKeyReleased(e -> {
         this.held.remove(e.getCode());
         e.consume();
      });
      target.setOnMousePressed((MouseEvent e) -> {
         Point2D point = canvas == null
                 ? new Point2D(e.getSceneX(), e.getSceneY())
                 : canvas.sceneToLocal(e.getSceneX(), e.getSceneY());
         mouseX = point.getX();
         mouseY = point.getY();
         mouseClicked = true;
      });
   }

   /**
    * Checks whether the specified input key is currently held.
    *
    * @param keys keys used by the operation
    * @return true if the check succeeds; false otherwise
    */
   public boolean down(KeyCode... keys) {
      for (KeyCode k : keys) {
         if (this.held.contains(k)) {
            return true;
         }
      }

      return false;
   }

   /**
    * Checks whether the specified key was pressed during the current frame.
    *
    * @param k catalog category
    * @return true if the check succeeds; false otherwise
    */
   public boolean tap(KeyCode k) {
      return this.pressed.contains(k);
   }

   /**
    * Calculates horizontal movement from the current input state.
    *
    * @return the horizontal result
    */
   public int horizontal() {
      return (this.down(KeyCode.D, KeyCode.RIGHT) ? 1 : 0) - (this.down(KeyCode.A, KeyCode.LEFT) ? 1 : 0);
   }

   /**
    * Calculates vertical movement from the current input state.
    *
    * @return the vertical result
    */
   public int vertical() {
      return (this.down(KeyCode.S, KeyCode.DOWN) ? 1 : 0) - (this.down(KeyCode.W, KeyCode.UP) ? 1 : 0);
   }
   /**
    * Returns the current mouse x.
    *
    * @return the mouse x result
    */
   public double mouseX() {
      return mouseX;
   }

   /**
    * Returns the current mouse y.
    *
    * @return the mouse y result
    */
   public double mouseY() {
      return mouseY;
   }

   /**
    * Returns the current mouse clicked.
    *
    * @return true if the check succeeds; false otherwise
    */
   public boolean mouseClicked() {
      return mouseClicked;
   }

   /** Clears the pending mouse-click flag. */
   public void clearMouseClick() {
      mouseClicked = false;
   }

   /** Clears transient input state at the end of a frame. */
   public void endFrame() {
      this.pressed.clear();
      mouseClicked = false;
   }

   /** Clears the stored state. */
   public void clear() {
      this.held.clear();
      this.pressed.clear();
      mouseClicked = false;
   }
}
