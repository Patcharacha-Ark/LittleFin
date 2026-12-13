package littlefin.scene;

import javafx.scene.canvas.GraphicsContext;

/** Defines the update and rendering contract for a game scene. */
public interface GameView {
   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param deltaTime elapsed time in seconds
    */
   void update(double deltaTime);

   /**
    * Draws the current state to the supplied graphics context.
    *
    * @param graphics graphics used by the operation
    */
   void render(GraphicsContext graphics);
}
