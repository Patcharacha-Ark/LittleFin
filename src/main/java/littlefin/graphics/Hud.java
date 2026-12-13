package littlefin.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/** Draws the on-screen location and control information. */
public final class Hud {

   /** Creates a hud instance. */
   private Hud() {
   }

   /**
    * Draws the  using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param title text displayed on the button or HUD
    * @param controls control instructions to display
    * @param details optional diagnostic detail text
    * @param debug whether diagnostic information is enabled
    */
   public static void draw(
           GraphicsContext g,
           String title,
           String controls,
           String details,
           boolean debug
   ) {
      g.setFill(Color.rgb(15, 34, 40, 0.78));
      g.fillRoundRect(20, 20, 660, 72, 14, 14);

      g.setFill(Color.web("#fff5d8"));

      g.setFont(Font.font("Monospaced", 21));
      g.fillText(title, 36, 47);

      g.setFont(Font.font("Monospaced", 15));
      g.fillText(controls, 36, 73);
   }
}