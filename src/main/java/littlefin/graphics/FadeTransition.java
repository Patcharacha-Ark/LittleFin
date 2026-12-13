package littlefin.graphics;

/** Controls fade transitions and invokes the scene swap callback. */
public final class FadeTransition {
   /** Phase offset used to vary animation or movement. */
   private int phase;
   /** Alpha used by this fade transition. */
   private double alpha;
   /** Swap used by this fade transition. */
   private Runnable swap;

   /**
    * Checks whether the fade transition is in progress.
    *
    * @return true if the check succeeds; false otherwise
    */
   public boolean active() {
      return this.phase != 0;
   }

   /**
    * Returns the current transition opacity.
    *
    * @return the alpha result
    */
   public double alpha() {
      return this.alpha;
   }

   /**
    * Initializes and displays the application or starts the requested operation.
    *
    * @param swap swap used by the operation
    */
   public void start(Runnable swap) {
      if (!this.active()) {
         this.swap = swap;
         this.phase = 1;
         this.alpha = 0.0;
      }
   }

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param dt elapsed time in seconds
    */
   public void update(double dt) {
      if (this.phase == 1) {
         this.alpha = Math.min(1.0, this.alpha + dt / 0.35);
         if (this.alpha >= 1.0) {
            this.swap.run();
            this.swap = null;
            this.phase = 2;
         }
      } else if (this.phase == 2) {
         this.alpha = Math.max(0.0, this.alpha - dt / 0.35);
         if (this.alpha <= 0.0) {
            this.phase = 0;
         }
      }
   }
}
