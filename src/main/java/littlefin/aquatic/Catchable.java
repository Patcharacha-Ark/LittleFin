package littlefin.aquatic;

/** Defines the contract for capturing aquatic entities. */
public interface Catchable {
   /**
    * Checks whether the selected weapon may capture this entity.
    *
    * @param weapon weapon type to check
    * @return true if the check succeeds; false otherwise
    */
   boolean canBeCaughtBy(WeaponType weapon);

   /**
    * Checks whether the entity has already been captured.
    *
    * @return true if the check succeeds; false otherwise
    */
   boolean isCaught();

   /** Marks the entity as captured. */
   void capture();
}
