package littlefin.aquatic;

import littlefin.world.Location;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

/** Tests spawning rules and collection safety in AquaticManager. */
class AquaticManagerTest {

    @Test
    void spawnsOnlySpeciesFromSelectedHabitat() {
        AquaticManager manager = new AquaticManager(
                Location.RIVER, ActiveTime.DAY, true, 500,
                species -> species.activeTime
        );

        assertFalse(manager.entities().isEmpty());
        assertTrue(manager.entities().stream()
                .allMatch(entity -> entity.species.habitat == Location.RIVER));
    }

    @Test
    void filtersSpeciesBySelectedTimeWhenAllTimesIsFalse() {
        AquaticManager dayManager = new AquaticManager(
                Location.RIVER, ActiveTime.DAY, false, 500,
                species -> species.activeTime
        );

        assertTrue(dayManager.entities().stream()
                .allMatch(entity -> entity.species.activeTime.matches(ActiveTime.DAY)));
    }

    @Test
    void includesAllSpeciesWhenAllTimesIsTrue() {
        AquaticManager manager = new AquaticManager(
                Location.RIVER, ActiveTime.DAY, true, 500,
                species -> species.activeTime
        );

        long expected = java.util.Arrays.stream(AquaticSpecies.values())
                .filter(species -> species.habitat == Location.RIVER)
                .mapToLong(species -> species.population)
                .sum();

        assertEquals(expected, manager.entities().size());
    }

    @Test
    void returnsReadOnlyEntityList() {
        AquaticManager manager = new AquaticManager(
                Location.POND, ActiveTime.DAY, true, 500,
                species -> species.activeTime
        );

        assertThrows(UnsupportedOperationException.class,
                () -> manager.entities().clear());
    }
}
