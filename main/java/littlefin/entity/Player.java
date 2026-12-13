package littlefin.entity;

import littlefin.config.GameConfig;

public final class Player {
   public double x;
   public double y;
   public int direction = 2;
   public boolean moving;

   public Player(double x, double y) {
      this.x = x;
      this.y = y;
   }

   public void update(int dx, int dy, double dt) {
      this.moving = dx != 0 || dy != 0;
      if (this.moving) {
         double length = Math.hypot(dx, dy);
         this.x = GameConfig.clamp(this.x + dx / length * 240.0 * dt, 36.0, 3804.0);
         this.y = GameConfig.clamp(this.y + dy / length * 240.0 * dt, 36.0, 2094.0);
         this.direction = (int)Math.round(Math.atan2(dy, dx) / (Math.PI / 4));
         this.direction = (this.direction + 8) % 8;
      }
   }
}
