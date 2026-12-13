package littlefin.aquatic;

import littlefin.entity.Player;

/** Implements the short-range hand net. */
public final class HandNet implements Weapon {
   /**
    * Returns the weapon type.
    *
    * @return the capture weapon type
    */
   @Override
   public WeaponType type() {
      return WeaponType.HAND_NET;
   }

   /**
    * Returns the delay between uses of the weapon.
    *
    * @return the delay between weapon uses in seconds
    */
   @Override
   public double cooldown() {
      return 0.45;
   }

   /**
    * Applies the weapon-specific capture action.
    *
    * @param d relative order or direction adjustment
    * @param p player participating in the operation
    */
   @Override
   public void use(DiveSession d, Player p) {
      d.swing(p);
   }
}
