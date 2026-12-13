package littlefin.aquatic;

import littlefin.entity.Player;

public class Fish extends AquaticEntity {
   public Fish(AquaticSpecies s, double x, double y, double phase) {
      super(s, x, y, phase);
      if (s.creature) {
         throw new IllegalArgumentException("Not a fish");
      }
   }



   @Override
   public void update(double dt, Player p, DiveOxygen health) {
      this.move(dt, p, health, false);
   }
}
