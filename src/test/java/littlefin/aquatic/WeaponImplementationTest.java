package littlefin.aquatic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the concrete weapon implementations and their configuration. */
class WeaponImplementationTest {

    @Test
    void handNetHasCorrectTypeAndCooldown() {
        Weapon weapon = new HandNet();

        assertEquals(WeaponType.HAND_NET, weapon.type());
        assertEquals(0.45, weapon.cooldown(), 1e-9);
    }

    @Test
    void netGunHasCorrectTypeAndCooldown() {
        Weapon weapon = new NetGun();

        assertEquals(WeaponType.NET_GUN, weapon.type());
        assertEquals(0.8, weapon.cooldown(), 1e-9);
    }

    @Test
    void bothWeaponsImplementWeaponInterface() {
        assertInstanceOf(Weapon.class, new HandNet());
        assertInstanceOf(Weapon.class, new NetGun());
    }
}
