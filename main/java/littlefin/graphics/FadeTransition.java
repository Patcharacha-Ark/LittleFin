package littlefin.graphics;

public final class FadeTransition {
   private int phase;
   private double alpha;
   private Runnable swap;

   public boolean active() {
      return this.phase != 0;
   }

   public double alpha() {
      return this.alpha;
   }

   public void start(Runnable swap) {
      if (!this.active()) {
         this.swap = swap;
         this.phase = 1;
         this.alpha = 0.0;
      }
   }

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
