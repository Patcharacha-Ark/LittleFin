package littlefin.aquatic;

import littlefin.entity.Player;

public interface Weapon {
   WeaponType type();

   double cooldown();

   void use(DiveSession var1, Player var2);
}
