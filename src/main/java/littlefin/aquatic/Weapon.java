package littlefin.aquatic;

import littlefin.entity.Player;

/** Defines the shared behavior of capture equipment. */
public interface Weapon {
   /**
    * Returns the weapon type.
    *
    * @return the capture weapon type
    */
   WeaponType type();

   /**
    * Returns the delay between uses of the weapon.
    *
    * @return the delay between weapon uses in seconds
    */
   double cooldown();

   /**
    * Applies the weapon-specific capture action.
    *
    * @param session active diving session
    * @param player player participating in the operation
    */
   void use(DiveSession session, Player player);
}
