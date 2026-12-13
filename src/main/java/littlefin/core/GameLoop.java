package littlefin.core;

import javafx.animation.AnimationTimer;

/** Advances the game and renders frames using the JavaFX animation timer. */
public final class GameLoop extends AnimationTimer {
   /** Manager used by this game loop. */
   private final SceneManager manager;
   /** Input used by this game loop. */
   private final InputManager input;
   /** Timestamp of the previous animation frame. */
   private long last;

   /**
    * Creates a game loop with the supplied configuration.
    *
    * @param manager manager used by the operation
    * @param input input manager providing keyboard and mouse state
    */
   public GameLoop(SceneManager manager, InputManager input) {
      this.manager = manager;
      this.input = input;
   }

   /**
    * Processes an animation frame and advances the game loop.
    *
    * @param now now used by the operation
    */
   public void handle(long now) {
      double dt = this.last == 0L ? 0.0 : Math.min((now - this.last) / 1.0E9, 0.05);
      this.last = now;
      this.manager.update(dt);
      this.manager.render();
      this.input.endFrame();
   }
}
