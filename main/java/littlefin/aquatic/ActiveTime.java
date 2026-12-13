package littlefin.aquatic;

public enum ActiveTime {
   DAY,
   NIGHT,
   ALL_DAY;

   public boolean matches(ActiveTime now) {
      return this == ALL_DAY || this == now;
   }
}