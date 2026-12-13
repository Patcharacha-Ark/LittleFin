package littlefin.graphics;

import littlefin.config.GameConfig;

/** Tracks the viewport origin and follows a target within world bounds. */
public final class Camera {
   /** Width used by this camera. */
   private final double width;
   /** Height used by this camera. */
   private final double height;
   /** Horizontal position in world or local coordinates. */
   public double x;
   /** Vertical position in world or local coordinates. */
   public double y;

   /**
    * Creates a camera with the supplied configuration.
    *
    * @param width width in pixels
    * @param height height in pixels
    */
   public Camera(double width, double height) {
      this.width = width;
      this.height = height;
   }

   /**
    * Moves the camera directly to the target within world bounds.
    *
    * @param targetX target x used by the operation
    * @param targetY target y used by the operation
    */
   public void snap(double targetX, double targetY) {
      this.x = GameConfig.clamp(targetX - 640.0, 0.0, Math.max(0.0, this.width - 1280.0));
      this.y = GameConfig.clamp(targetY - 400.0, 0.0, Math.max(0.0, this.height - 800.0));
   }

   /**
    * Updates the camera position to follow the target within world bounds.
    *
    * @param targetX target x used by the operation
    * @param targetY target y used by the operation
    * @param dt elapsed time in seconds
    */
   public void follow(double targetX, double targetY, double dt) {
      double tx = GameConfig.clamp(targetX - 640.0, 0.0, Math.max(0.0, this.width - 1280.0));
      double ty = GameConfig.clamp(targetY - 400.0, 0.0, Math.max(0.0, this.height - 800.0));
      double a = 1.0 - Math.exp(-9.0 * dt);
      this.x = this.x + (tx - this.x) * a;
      this.y = this.y + (ty - this.y) * a;
   }
}
