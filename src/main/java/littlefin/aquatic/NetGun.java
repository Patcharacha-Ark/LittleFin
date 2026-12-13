package littlefin.aquatic;

import littlefin.entity.Player;

/** Implements the ranged net-launching weapon. */
public final class NetGun implements Weapon {
   /**
    * Returns the weapon type.
    *
    * @return the capture weapon type
    */
   @Override
   public WeaponType type() {
      return WeaponType.NET_GUN;
   }

   /**
    * Returns the delay between uses of the weapon.
    *
    * @return the delay between weapon uses in seconds
    */
   @Override
   public double cooldown() {
      return 0.8;
   }

   /**
    * Applies the weapon-specific capture action.
    *
    * @param d relative order or direction adjustment
    * @param p player participating in the operation
    */
   @Override
   public void use(DiveSession d, Player p) {
      d.shoot(p);
   }
}
