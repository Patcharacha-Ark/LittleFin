package littlefin.aquatic;

import littlefin.config.GameConfig;
import littlefin.entity.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests shared aquatic entity behavior and Fish/Creature type rules. */
class AquaticEntityTest {

    @Test
    void fishRejectsCreatureSpecies() {
        assertThrows(IllegalArgumentException.class,
                () -> new Fish(AquaticSpecies.DWARF_SHRIMP, 100, 200, 0));
    }

    @Test
    void creatureRejectsFishSpecies() {
        assertThrows(IllegalArgumentException.class,
                () -> new Creature(AquaticSpecies.GUPPY, 100, 200, 0));
    }

    @Test
    void fishAcceptsFishSpecies() {
        Fish fish = new Fish(AquaticSpecies.GUPPY, 100, 200, 0);

        assertEquals(AquaticSpecies.GUPPY, fish.species);
        assertFalse(fish.isCaught());
    }

    @Test
    void creatureAcceptsCreatureSpecies() {
        Creature creature = new Creature(AquaticSpecies.DWARF_SHRIMP, 100, 200, 0);

        assertEquals(AquaticSpecies.DWARF_SHRIMP, creature.species);
        assertFalse(creature.isCaught());
    }

    @Test
    void captureMarksEntityAndPreventsAnotherCapture() {
        Fish fish = new Fish(AquaticSpecies.GUPPY, 100, 200, 0);

        assertTrue(fish.canBeCaughtBy(WeaponType.HAND_NET));
        fish.capture();

        assertTrue(fish.isCaught());
        assertFalse(fish.canBeCaughtBy(WeaponType.HAND_NET));
    }

    @Test
    void entityRequiresWeaponAssignedToItsSpecies() {
        Fish guppy = new Fish(AquaticSpecies.GUPPY, 100, 200, 0);
        Fish peaPuffer = new Fish(AquaticSpecies.PEA_PUFFER, 100, 200, 0);

        assertTrue(guppy.canBeCaughtBy(WeaponType.HAND_NET));
        assertFalse(guppy.canBeCaughtBy(WeaponType.NET_GUN));

        assertTrue(peaPuffer.canBeCaughtBy(WeaponType.NET_GUN));
        assertFalse(peaPuffer.canBeCaughtBy(WeaponType.HAND_NET));
    }

    @Test
    void reportsDistanceAndCaptureRadius() {
        Fish fish = new Fish(AquaticSpecies.GUPPY, 100, 200, 0);

        assertEquals(5.0, fish.distance(103, 204), 1e-9);
        assertEquals(AquaticSpecies.GUPPY.size * 0.35, fish.radius(), 1e-9);
    }

    @Test
    void tankSpaceDependsOnSpeciesSize() {
        assertEquals(1, new Fish(AquaticSpecies.GUPPY, 0, 0, 0).getTankSpace());
        assertEquals(2, new Fish(AquaticSpecies.GOLDEN_TROUT, 0, 0, 0).getTankSpace());
        assertEquals(3, new Fish(AquaticSpecies.AROWANA, 0, 0, 0).getTankSpace());
    }

    @Test
    void stationaryCreatureRemainsAtSeabedAfterUpdate() {
        Creature anemone = new Creature(AquaticSpecies.SEA_ANEMONE, 300, 400, 0);
        Player player = new Player(100, 100);
        DiveOxygen oxygen = new DiveOxygen();

        anemone.update(0.5, player, oxygen);

        assertEquals(GameConfig.LAKEBED - AquaticSpecies.SEA_ANEMONE.size / 2.0,
                anemone.y(), 1e-9);
    }
}
