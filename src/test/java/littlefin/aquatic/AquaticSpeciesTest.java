package littlefin.aquatic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import littlefin.world.Location;
import java.util.Arrays;
/** Tests the behavior and boundary conditions of AquaticSpecies. */
class AquaticSpeciesTest {

    /** Tests habitat counts. */
    @Test
    void habitatCounts() {
        for (var location : new Location[]{Location.POND, Location.RIVER, Location.SEA}) {
            assertEquals(15, Arrays.stream(AquaticSpecies.values()).filter(s -> s.habitat == location).count());
        }
    }

    /** Tests weapon matches temperament. */
    @Test
    void weaponMatchesTemperament() {
        for (var species : AquaticSpecies.values()) {
            assertEquals(species.temperament == Temperament.AGGRESSIVE ? WeaponType.NET_GUN : WeaponType.HAND_NET, species.requiredWeapon());
        }
    }

    /** Tests valid depth and population. */
    @Test
    void validDepthAndPopulation() {
        for (var species : AquaticSpecies.values()) {
            assertTrue(species.minDepth >= 0 && species.maxDepth <= 1 && species.minDepth <= species.maxDepth, species.name());
            assertTrue(species.population > 0, species.name());
            assertTrue(species.size > 0, species.name());
        }
    }

    /** Tests sprite path matches category. */
    @Test
    void spritePathMatchesCategory() {
        assertEquals("sprites/fish/river/guppy.gif", AquaticSpecies.GUPPY.spritePath());
        assertEquals("sprites/creature/sea/sea_star.gif", AquaticSpecies.SEA_STAR.spritePath());
    }

}
