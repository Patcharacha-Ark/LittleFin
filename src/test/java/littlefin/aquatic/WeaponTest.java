package littlefin.aquatic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the behavior and boundary conditions of Weapon. */
class WeaponTest {

    /** Tests weapon types and cooldowns. */
    @Test
    void weaponTypesAndCooldowns() {
        Weapon hand = new HandNet();
        Weapon gun = new NetGun();
        assertEquals(WeaponType.HAND_NET, hand.type());
        assertEquals(WeaponType.NET_GUN, gun.type());
        assertTrue(hand.cooldown() > 0);
        assertTrue(gun.cooldown() > hand.cooldown());
    }

}
