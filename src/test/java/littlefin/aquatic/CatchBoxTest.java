package littlefin.aquatic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
/** Tests the behavior and boundary conditions of CatchBox. */
class CatchBoxTest {

    /** Tests empty box. */
    @Test
    void emptyBox() {
        var box = new CatchBox(2);
        assertEquals(0, box.size());
        assertEquals(2, box.capacity());
        assertEquals(0, box.count(AquaticSpecies.GUPPY));
    }

    /** Tests capacity and repeated species. */
    @Test
    void capacityAndRepeatedSpecies() {
        var box = new CatchBox(2);
        assertTrue(box.add(AquaticSpecies.GUPPY));
        assertTrue(box.add(AquaticSpecies.GUPPY));
        assertFalse(box.add(AquaticSpecies.KOI));
        assertEquals(2, box.count(AquaticSpecies.GUPPY));
    }

    /** Tests remove and clear. */
    @Test
    void removeAndClear() {
        var box = new CatchBox(3);
        box.add(AquaticSpecies.KOI);
        box.add(AquaticSpecies.KOI);
        assertTrue(box.remove(AquaticSpecies.KOI));
        assertEquals(1, box.size());
        assertTrue(box.remove(AquaticSpecies.KOI));
        assertFalse(box.remove(AquaticSpecies.KOI));
        box.add(AquaticSpecies.GUPPY);
        box.clear();
        assertEquals(0, box.size());
    }

    /** Tests snapshot is read only and independent. */
    @Test
    void snapshotIsReadOnlyAndIndependent() {
        var box = new CatchBox(3);
        box.add(AquaticSpecies.KOI);
        var snapshot = box.items();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
        box.clear();
        assertEquals(1, snapshot.get(AquaticSpecies.KOI).intValue());
    }

    /** Tests restore rejects invalid data without changing box. */
    @Test
    void restoreRejectsInvalidDataWithoutChangingBox() {
        var box = new CatchBox(2);
        box.add(AquaticSpecies.KOI);
        assertThrows(IllegalArgumentException.class, () -> box.restoreItems(Map.of(AquaticSpecies.GUPPY, 3)));
        assertThrows(IllegalArgumentException.class, () -> box.restoreItems(Map.of(AquaticSpecies.GUPPY, 0)));
        assertEquals(1, box.count(AquaticSpecies.KOI));
        box.restoreItems(Map.of(AquaticSpecies.GUPPY, 2));
        assertEquals(2, box.size());
        assertEquals(0, box.count(AquaticSpecies.KOI));
    }

}
