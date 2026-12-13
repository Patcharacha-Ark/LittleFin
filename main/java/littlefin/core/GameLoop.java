package littlefin.core;

import javafx.animation.AnimationTimer;

public final class GameLoop extends AnimationTimer {
   private final SceneManager manager;
   private final InputManager input;
   private long last;

   public GameLoop(SceneManager manager, InputManager input) {
      this.manager = manager;
      this.input = input;
   }

   public void handle(long now) {
      double dt = this.last == 0L ? 0.0 : Math.min((now - this.last) / 1.0E9, 0.05);
      this.last = now;
      this.manager.update(dt);
      this.manager.render();
      this.input.endFrame();
   }
}
