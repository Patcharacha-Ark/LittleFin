package littlefin.aquarium;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import littlefin.aquarium.Catalog.*;
import littlefin.aquarium.Tank.ObjectInTank;
/** Tests the behavior and boundary conditions of Catalog. */
class CatalogTest {

    /** Tests catalog counts. */
    @Test
    void catalogCounts() {
        var catalog = new Catalog();
        assertEquals(18, catalog.items.values().stream().filter(i -> i.kind() == Kind.PLANT).count());
        assertEquals(9, catalog.items.values().stream().filter(i -> i.kind() == Kind.DECOR).count());
        assertEquals(45, catalog.items.values().stream().filter(Item::animal).count());
    }

    /** Tests item classification. */
    @Test
    void itemClassification() {
        var catalog = new Catalog();
        var plant = catalog.items.get("java_moss");
        assertTrue(plant.living());
        assertFalse(plant.animal());
        assertFalse(plant.compatible(Water.SALTWATER));
        var decor = catalog.items.get("driftwood");
        assertFalse(decor.living());
        assertTrue(decor.compatible(Water.SALTWATER));
    }

    /** Tests tank sizes increase capacity. */
    @Test
    void tankSizesIncreaseCapacity() {
        assertTrue(Size.LARGE.fish > Size.MEDIUM.fish);
        assertTrue(Size.MEDIUM.fish > Size.SMALL.fish);
    }

}
