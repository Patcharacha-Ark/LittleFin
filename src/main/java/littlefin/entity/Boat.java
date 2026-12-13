
package littlefin.entity;

import littlefin.config.GameConfig;
import littlefin.audio.SoundManager;

/** Tracks the boat position, facing direction and paddling sound. */
public final class Boat {

   /** Constant defining the draw width. */
   public static final double DRAW_WIDTH = 240.0;

   /** Horizontal position in world or local coordinates. */
   public double x = 640.0;
   /** Current facing direction. */
   public int facing = 1;

   /** Whether paddling sound playing is active or enabled. */
   private boolean paddlingSoundPlaying = false;

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param direction movement or facing direction
    * @param dt elapsed time in seconds
    */
   public void update(int direction, double dt) {

      if (direction != 0) {
         this.facing = direction;

         this.x = GameConfig.clamp(
                 this.x + direction * 300.0 * dt,
                 120.0,
                 3720.0
         );

         // Start paddling sound when boat moves
         if (!this.paddlingSoundPlaying) {
            SoundManager.loop("padding");
            this.paddlingSoundPlaying = true;
         }

      } else {

         // Stop paddling sound when boat stops
         if (this.paddlingSoundPlaying) {
            SoundManager.stop("padding");
            this.paddlingSoundPlaying = false;
         }
      }
   }

   /** Stops paddling sound. */
   public void stopPaddlingSound() {
      if (this.paddlingSoundPlaying) {
         SoundManager.stop("padding");
         this.paddlingSoundPlaying = false;
      }
   }
}
