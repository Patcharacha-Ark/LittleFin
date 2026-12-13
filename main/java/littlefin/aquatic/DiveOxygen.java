
package littlefin.aquatic;

public final class DiveOxygen {

   public static final int MAX_OXYGEN = 100;

   private double oxygen = MAX_OXYGEN;
   private double immunity;

   // Oxygen decreases every second underwater.
   private static final double OXYGEN_DRAIN_RATE = 0.5;

   public int oxygen() {
      return (int) Math.ceil(this.oxygen);
   }

   public void update(double dt) {
      this.immunity = Math.max(0.0, this.immunity - dt);

      // Drain oxygen continuously.
      this.oxygen = Math.max(
              0.0,
              this.oxygen - OXYGEN_DRAIN_RATE * dt
      );
   }

   public boolean hit(int damage) {
      if (damage > 0 && this.immunity <= 0.0 && this.oxygen > 0) {
         this.oxygen = Math.max(0.0, this.oxygen - damage);
         this.immunity = 1.0;
         return true;
      }

      return false;
   }

   public boolean dead() {
      return this.oxygen <= 0.0;
   }

   public void refill() {
      this.oxygen = MAX_OXYGEN;
   }
}
