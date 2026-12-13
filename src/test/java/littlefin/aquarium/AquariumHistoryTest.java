package littlefin.aquarium;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import littlefin.aquarium.Catalog.*;
import littlefin.aquarium.Tank.ObjectInTank;
import littlefin.aquatic.*;
/** Tests the behavior and boundary conditions of AquariumHistory. */
class AquariumHistoryTest {

    /** Tests undo redo conserves fish. */
    @Test
    void undoRedoConservesFish() {
        var history = new AquariumHistory();
        var box = new CatchBox(10);
        box.add(AquaticSpecies.GUPPY);
        Tank[] tanks = {new Tank(Size.SMALL, Water.FRESHWATER), null, null};
        history.checkpoint(tanks, box);
        box.remove(AquaticSpecies.GUPPY);
        tanks[0].addObject(new ObjectInTank("guppy", 100, 100, Layer.MIDDLE, false));
        tanks = history.restore(true, tanks, box);
        assertEquals(1, box.count(AquaticSpecies.GUPPY));
        assertTrue(tanks[0].getObjects().isEmpty());
        tanks = history.restore(false, tanks, box);
        assertEquals(0, box.size());
        assertEquals(1, tanks[0].getObjects().size());
    }

    /** Tests new edit clears redo. */
    @Test
    void newEditClearsRedo() {
        var history = new AquariumHistory();
        Tank[] tanks = {new Tank(Size.SMALL, Water.FRESHWATER), null, null};
        history.checkpoint(tanks, null);
        tanks[0].sculpt(0, 30);
        tanks = history.restore(true, tanks, null);
        history.checkpoint(tanks, null);
        assertNull(history.restore(false, tanks, null));
    }

    /** Tests empty and cleared history. */
    @Test
    void emptyAndClearedHistory() {
        var history = new AquariumHistory();
        Tank[] tanks = new Tank[3];
        assertNull(history.restore(true, tanks, null));
        history.checkpoint(tanks, null);
        history.clear();
        assertNull(history.restore(true, tanks, null));
    }

    /** Tests history limit. */
    @Test
    void historyLimit() {
        var history = new AquariumHistory();
        Tank[] tanks = new Tank[3];
        for (int i = 0; i < 45; i++) history.checkpoint(tanks, null);
        for (int i = 0; i < 40; i++) {
            tanks = history.restore(true, tanks, null);
            assertNotNull(tanks);
        }
        assertNull(history.restore(true, tanks, null));
    }

}
