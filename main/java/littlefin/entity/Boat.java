package littlefin.entity;

import littlefin.config.GameConfig;

public final class Boat {
   public static final double DRAW_WIDTH = 240.0;
   public double x = 640.0;
   public int facing = 1;

   public void update(int direction, double dt) {
      if (direction != 0) {
         this.facing = direction;
      }

      this.x = GameConfig.clamp(this.x + direction * 300.0 * dt, 120.0, 3720.0);
   }
}
