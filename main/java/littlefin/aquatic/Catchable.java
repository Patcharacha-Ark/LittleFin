package littlefin.aquatic;

public interface Catchable {
   boolean canBeCaughtBy(WeaponType var1);

   boolean isCaught();

   void capture();
}
