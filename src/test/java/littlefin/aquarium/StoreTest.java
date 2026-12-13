package littlefin.aquarium;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import littlefin.aquarium.Catalog.*;
import littlefin.aquarium.Tank.ObjectInTank;
import java.io.UncheckedIOException;
/** Tests the behavior and boundary conditions of Store. */
class StoreTest {

    /** Tests snapshot round trip and independence. */
    @Test
    void snapshotRoundTripAndIndependence() {
        var tank = new Tank(Size.SMALL, Water.FRESHWATER);
        tank.sculpt(0, 30);
        tank.addObject(new ObjectInTank("java_moss", 100, 100, Layer.FRONT, false));
        var snapshot = Store.snapshot(new Tank[]{tank, null, null});
        tank.sculpt(0, -100);
        var restored = Store.restore(snapshot);
        assertEquals(3, restored.length);
        assertNull(restored[1]);
        assertEquals(30, restored[0].getSandHeight(0), 1e-8);
        assertEquals("java_moss", restored[0].getObjects().get(0).id);
    }

    /** Tests rejects corrupt snapshot. */
    @Test
    void rejectsCorruptSnapshot() {
        assertThrows(UncheckedIOException.class, () -> Store.restore(new byte[]{1,2,3}));
    }

    /** Tests rejects invalid tank count. */
    @Test
    void rejectsInvalidTankCount() {
        assertThrows(UncheckedIOException.class, () -> Store.restore(Store.snapshot(new Tank[2])));
    }

}
