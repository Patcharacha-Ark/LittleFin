package littlefin.aquarium;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import littlefin.aquarium.Catalog.*;
import littlefin.aquarium.Tank.ObjectInTank;
import littlefin.aquatic.AquaticSpecies;
import littlefin.aquatic.CatchBox;
/** Tests the behavior and boundary conditions of AquariumEditorController. */
class AquariumEditorControllerTest {

    /** Tests placement consumes inventory only on success. */
    @Test
    void placementConsumesInventoryOnlyOnSuccess() {
        var catalog = new Catalog();
        var editor = new AquariumEditorController(catalog);
        var tank = new Tank(Size.SMALL, Water.FRESHWATER);
        var box = new CatchBox(2);
        var fish = catalog.items.get("assets/sprites/fish/river/guppy.gif");
        assertNotNull(fish);
        assertNull(editor.place(tank, fish, 100, 100, Layer.MIDDLE, box, AquaticSpecies.GUPPY));
        box.add(AquaticSpecies.GUPPY);
        assertNotNull(editor.place(tank, fish, 100, 100, Layer.MIDDLE, box, AquaticSpecies.GUPPY));
        assertEquals(0, box.size());
        assertEquals(1, tank.getObjects().size());
    }

    /** Tests wrong water does not consume fish. */
    @Test
    void wrongWaterDoesNotConsumeFish() {
        var catalog = new Catalog();
        var editor = new AquariumEditorController(catalog);
        var tank = new Tank(Size.SMALL, Water.SALTWATER);
        var box = new CatchBox(2);
        box.add(AquaticSpecies.GUPPY);
        var fish = catalog.items.get("assets/sprites/fish/river/guppy.gif");
        assertNotNull(fish);
        assertNull(editor.place(tank, fish, 100, 100, Layer.MIDDLE, box, AquaticSpecies.GUPPY));
        assertEquals(1, box.size());
    }

    /** Tests move clamps to tank. */
    @Test
    void moveClampsToTank() {
        var catalog = new Catalog();
        var editor = new AquariumEditorController(catalog);
        var tank = new Tank(Size.SMALL, Water.FRESHWATER);
        var object = editor.place(tank, catalog.items.get("java_moss"), 100, 100, Layer.FRONT, null, null);
        assertNotNull(object);
        editor.move(tank, object, -100, 900);
        assertEquals(0, object.x, 1e-8);
        assertEquals(300, object.y, 1e-8);
    }

}
