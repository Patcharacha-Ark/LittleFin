package littlefin.aquatic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests enum rules used by aquatic movement, temperament and weapon selection. */
class MovementAndSpeciesRulesTest {

    @Test
    void activeTimeMatchesDayNightAndAllDay() {
        assertTrue(ActiveTime.DAY.matches(ActiveTime.DAY));
        assertFalse(ActiveTime.DAY.matches(ActiveTime.NIGHT));
        assertTrue(ActiveTime.ALL_DAY.matches(ActiveTime.DAY));
        assertTrue(ActiveTime.ALL_DAY.matches(ActiveTime.NIGHT));
    }

    @Test
    void aggressiveSpeciesRequireNetGun() {
        for (AquaticSpecies species : AquaticSpecies.values()) {
            if (species.temperament == Temperament.AGGRESSIVE) {
                assertEquals(WeaponType.NET_GUN, species.requiredWeapon(), species.name());
            }
        }
    }

    @Test
    void nonAggressiveSpeciesRequireHandNet() {
        for (AquaticSpecies species : AquaticSpecies.values()) {
            if (species.temperament != Temperament.AGGRESSIVE) {
                assertEquals(WeaponType.HAND_NET, species.requiredWeapon(), species.name());
            }
        }
    }

    @Test
    void allMovementTypesAreDefined() {
        assertEquals(7, Movement.values().length);
        assertNotNull(Movement.valueOf("NORMAL"));
        assertNotNull(Movement.valueOf("STATIONARY"));
    }
}
