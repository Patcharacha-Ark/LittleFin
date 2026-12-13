package littlefin.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public final class Hud {
   private Hud() {
   }

   public static void draw(GraphicsContext g, String title, String controls, String details, boolean debug) {
      g.setFill(Color.rgb(15, 34, 40, 0.78));
      g.fillRoundRect(20.0, 20.0, 660.0, debug ? 96.0 : 72.0, 14.0, 14.0);
      g.setFill(Color.web("#fff5d8"));
      g.setFont(Font.font("Monospaced", 21.0));
      g.fillText(title, 36.0, 47.0);
      g.setFont(Font.font("Monospaced", 15.0));
      g.fillText(controls, 36.0, 73.0);
      if (debug) {
         g.fillText(details, 36.0, 99.0);
      }
   }
}
