package littlefin.aquatic;

/** Defines the time-of-day availability of species. */
public enum ActiveTime {
   /** Defines the day option. */
   DAY,
   /** Defines the night option. */
   NIGHT,
   /** Defines the all day option. */
   ALL_DAY;

   /**
    * Checks whether the configured activity time matches the supplied time.
    *
    * @param now now used by the operation
    * @return true if the check succeeds; false otherwise
    */
   public boolean matches(ActiveTime now) {
      return this == ALL_DAY || this == now;
   }
}
