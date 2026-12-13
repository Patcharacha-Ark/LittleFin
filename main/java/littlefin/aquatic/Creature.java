package littlefin.aquatic;

import littlefin.entity.Player;

public class Creature extends AquaticEntity {
   public Creature(AquaticSpecies s, double x, double y, double phase) {
      super(s, x, y, phase);
      if (!s.creature) {
         throw new IllegalArgumentException("Not a creature");
      }
   }

   @Override
   public void update(double dt, Player p, DiveOxygen health) {
      this.move(dt, p, health, this.species.movement == Movement.BOTTOM_DWELLING || this.species.movement == Movement.STATIONARY);
   }
}
