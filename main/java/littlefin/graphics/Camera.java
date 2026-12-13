package littlefin.graphics;

import littlefin.config.GameConfig;

public final class Camera {
   private final double width;
   private final double height;
   public double x;
   public double y;

   public Camera(double width, double height) {
      this.width = width;
      this.height = height;
   }

   public void snap(double targetX, double targetY) {
      this.x = GameConfig.clamp(targetX - 640.0, 0.0, Math.max(0.0, this.width - 1280.0));
      this.y = GameConfig.clamp(targetY - 400.0, 0.0, Math.max(0.0, this.height - 800.0));
   }

   public void follow(double targetX, double targetY, double dt) {
      double tx = GameConfig.clamp(targetX - 640.0, 0.0, Math.max(0.0, this.width - 1280.0));
      double ty = GameConfig.clamp(targetY - 400.0, 0.0, Math.max(0.0, this.height - 800.0));
      double a = 1.0 - Math.exp(-9.0 * dt);
      this.x = this.x + (tx - this.x) * a;
      this.y = this.y + (ty - this.y) * a;
   }
}
