package littlefin.aquarium;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import littlefin.aquarium.Catalog.*;
import littlefin.aquarium.Tank.ObjectInTank;
/** Tests the behavior and boundary conditions of Tank. */
class TankTest {
    /** Catalog used by this tank test. */
    private final Catalog catalog = new Catalog();
    /** Tank used by this tank test. */
    private final Tank tank = new Tank(Size.SMALL, Water.FRESHWATER);
    /**
     * Provides the item test fixture.
     *
     * @param id catalog identifier
     * @return the item result
     */
    private Item item(String id) { return catalog.items.get(id); }
    /**
     * Provides the fish test fixture.
     *
     * @param water water type to check or configure
     * @return the fish result
     */
    private Item fish(Water water) { return catalog.items.values().stream().filter(i -> i.kind() == Kind.FISH && i.water() == water && i.space() == 1).findFirst().orElseThrow(); }
    /**
     * Provides the object test fixture.
     *
     * @param item catalog item being processed
     * @return the object result
     */
    private ObjectInTank object(Item item) { return new ObjectInTank(item.id(), 100, 100, item.layer(), false); }
    /** Tests sand clamps and cannot be mutated externally. */
    @Test
    void sandClampsAndCannotBeMutatedExternally() {
        tank.sculpt(0, 10000);
        assertEquals(105, tank.getSandHeight(0), 1e-8);
        var copy = tank.getSand();
        copy[0] = 0;
        assertEquals(105, tank.getSandHeight(0), 1e-8);
        tank.sculpt(0, -10000);
        assertEquals(0, tank.getSandHeight(0), 1e-8);
    }

    /** Tests layer ground offsets. */
    @Test
    void layerGroundOffsets() {
        assertEquals(300, tank.ground(100, Layer.FRONT), 1e-8);
        assertEquals(294, tank.ground(100, Layer.MIDDLE), 1e-8);
        assertEquals(288, tank.ground(100, Layer.BACK), 1e-8);
    }

    /** Tests rejects wrong water and full fish capacity. */
    @Test
    void rejectsWrongWaterAndFullFishCapacity() {
        assertEquals("Wrong water type", tank.canAdd(fish(Water.SALTWATER), catalog));
        var fish = fish(Water.FRESHWATER);
        for (int i = 0; i < Size.SMALL.fish; i++) {
            assertEquals("", tank.canAdd(fish, catalog));
            tank.addObject(object(fish));
        }
        assertEquals("Fish capacity full", tank.canAdd(fish, catalog));
    }

    /** Tests water change rejects incompatible animal. */
    @Test
    void waterChangeRejectsIncompatibleAnimal() {
        var fish = fish(Water.FRESHWATER);
        tank.addObject(object(fish));
        assertFalse(tank.changeWater(Water.SALTWATER, catalog));
        assertEquals(Water.FRESHWATER, tank.getWater());
    }

    /** Tests substrate compatibility and reset. */
    @Test
    void substrateCompatibilityAndReset() {
        assertThrows(IllegalArgumentException.class, () -> tank.setSubstrate(Tank.Substrate.CORAL_SAND));
        tank.setSubstrate(Tank.Substrate.AQUASOIL);
        assertTrue(tank.changeWater(Water.SALTWATER, catalog));
        assertEquals(Tank.Substrate.NATURAL_SAND, tank.getSubstrate());
    }

    /** Tests wrong water plant loses health. */
    @Test
    void wrongWaterPlantLosesHealth() {
        var plant = object(item("sea_lettuce"));
        tank.addObject(plant);
        tank.tick(catalog, 10);
        assertEquals(50, plant.health, 1e-8);
        tank.tick(catalog, 20);
        assertEquals(0, plant.health, 1e-8);
    }

    /** Tests compatible plant recovers. */
    @Test
    void compatiblePlantRecovers() {
        var plant = object(item("java_moss"));
        plant.health = 90;
        tank.addObject(plant);
        tank.tick(catalog, 10);
        assertEquals(100, plant.health, 1e-8);
    }

    /** Tests object list is read only. */
    @Test
    void objectListIsReadOnly() {
        var object = object(item("java_moss"));
        tank.addObject(object);
        assertThrows(UnsupportedOperationException.class, () -> tank.getObjects().clear());
        tank.removeObject(object);
        assertTrue(tank.getObjects().isEmpty());
    }

    /** Tests decoration capacity. */
    @Test
    void decorationCapacity() {
        var decor = item("driftwood");
        for (int i = 0; i < Size.SMALL.decor; i++) tank.addObject(object(decor));
        assertEquals("Decoration capacity full", tank.canAdd(decor, catalog));
    }

}
