package littlefin.aquatic;

import littlefin.entity.Player;

/** Represents an aquatic creature with the shared aquatic movement model. */
public class Creature extends AquaticEntity {
   /**
    * Creates a creature with the supplied configuration.
    *
    * @param s value supplied to the operation
    * @param x horizontal coordinate
    * @param y vertical coordinate
    * @param phase initial animation or movement phase
    */
   public Creature(AquaticSpecies s, double x, double y, double phase) {
      super(s, x, y, phase);
      if (!s.creature) {
         throw new IllegalArgumentException("Not a creature");
      }
   }

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param dt elapsed time in seconds
    * @param p player participating in the operation
    * @param health oxygen or health tracker affected by the operation
    */
   @Override
   public void update(double dt, Player p, DiveOxygen health) {
      this.move(dt, p, health, this.species.movement == Movement.BOTTOM_DWELLING || this.species.movement == Movement.STATIONARY);
   }
}
