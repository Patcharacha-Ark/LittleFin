
package littlefin.aquatic;

/** Tracks diving oxygen, depletion and temporary damage immunity. */
public final class DiveOxygen {

   /** Constant defining the max oxygen. */
   public static final int MAX_OXYGEN = 100;

   /** Current oxygen level. */
   private double oxygen = MAX_OXYGEN;
   /** Remaining time during which repeated damage is prevented. */
   private double immunity;

   // Oxygen decreases every second underwater.
   /** Rate at which oxygen is consumed during a dive. */
   private static final double OXYGEN_DRAIN_RATE = 0.5;

   /**
    * Returns the current oxygen.
    *
    * @return the current oxygen level
    */
   public int oxygen() {
      return (int) Math.ceil(this.oxygen);
   }

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param dt elapsed time in seconds
    */
   public void update(double dt) {
      this.immunity = Math.max(0.0, this.immunity - dt);

      // Drain oxygen continuously.
      this.oxygen = Math.max(
              0.0,
              this.oxygen - OXYGEN_DRAIN_RATE * dt
      );
   }

   /**
    * Applies damage subject to the current immunity state.
    *
    * @param damage damage amount associated with the species
    * @return true if the check succeeds; false otherwise
    */
   public boolean hit(int damage) {
      if (damage > 0 && this.immunity <= 0.0 && this.oxygen > 0) {
         this.oxygen = Math.max(0.0, this.oxygen - damage);
         this.immunity = 1.0;
         return true;
      }

      return false;
   }

   /**
    * Checks whether the tracked oxygen or health has been exhausted.
    *
    * @return true if the check succeeds; false otherwise
    */
   public boolean dead() {
      return this.oxygen <= 0.0;
   }

   /** Restores the oxygen supply. */
   public void refill() {
      this.oxygen = MAX_OXYGEN;
   }
}
