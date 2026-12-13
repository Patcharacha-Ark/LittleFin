package littlefin.core;

import java.util.EnumSet;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;

public final class InputManager {
   private final EnumSet<KeyCode> held = EnumSet.noneOf(KeyCode.class);
   private final EnumSet<KeyCode> pressed = EnumSet.noneOf(KeyCode.class);
   private double mouseX;
   private double mouseY;
   private boolean mouseClicked;

   public InputManager(Scene scene) {
      scene.setOnKeyPressed(e -> {
         if (this.held.add(e.getCode())) {
            this.pressed.add(e.getCode());
         }

         e.consume();
      });
      scene.setOnKeyReleased(e -> {
         this.held.remove(e.getCode());
         e.consume();
      });
      scene.setOnMousePressed((MouseEvent e) -> {
         mouseX = e.getX();
         mouseY = e.getY();
         mouseClicked = true;
      });
   }

   public boolean down(KeyCode... keys) {
      for (KeyCode k : keys) {
         if (this.held.contains(k)) {
            return true;
         }
      }

      return false;
   }

   public boolean tap(KeyCode k) {
      return this.pressed.contains(k);
   }

   public int horizontal() {
      return (this.down(KeyCode.D, KeyCode.RIGHT) ? 1 : 0) - (this.down(KeyCode.A, KeyCode.LEFT) ? 1 : 0);
   }

   public int vertical() {
      return (this.down(KeyCode.S, KeyCode.DOWN) ? 1 : 0) - (this.down(KeyCode.W, KeyCode.UP) ? 1 : 0);
   }
   public double mouseX() {
      return mouseX;
   }

   public double mouseY() {
      return mouseY;
   }

   public boolean mouseClicked() {
      return mouseClicked;
   }

   public void clearMouseClick() {
      mouseClicked = false;
   }

   public void endFrame() {
      this.pressed.clear();
   }

   public void clear() {
      this.held.clear();
      this.pressed.clear();
      mouseClicked = false;
   }
}
