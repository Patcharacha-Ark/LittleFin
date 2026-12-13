package littlefin.aquatic;

import littlefin.entity.Player;

public final class NetGun implements Weapon {
   @Override
   public WeaponType type() {
      return WeaponType.NET_GUN;
   }

   @Override
   public double cooldown() {
      return 0.8;
   }

   @Override
   public void use(DiveSession d, Player p) {
      d.shoot(p);
   }
}
