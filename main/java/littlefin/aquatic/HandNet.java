package littlefin.aquatic;

import littlefin.entity.Player;

public final class HandNet implements Weapon {
   @Override
   public WeaponType type() {
      return WeaponType.HAND_NET;
   }

   @Override
   public double cooldown() {
      return 0.45;
   }

   @Override
   public void use(DiveSession d, Player p) {
      d.swing(p);
   }
}
