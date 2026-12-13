package littlefin.aquatic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the behavior and boundary conditions of DiveOxygen. */
class DiveOxygenTest {

    /** Tests drains over time. */
    @Test
    void drainsOverTime() {
        var oxygen = new DiveOxygen();
        assertEquals(100, oxygen.oxygen());
        oxygen.update(20);
        assertEquals(90, oxygen.oxygen());
    }

    /** Tests depletion and refill. */
    @Test
    void depletionAndRefill() {
        var oxygen = new DiveOxygen();
        oxygen.update(300);
        assertTrue(oxygen.dead());
        assertEquals(0, oxygen.oxygen());
        oxygen.refill();
        assertFalse(oxygen.dead());
        assertEquals(100, oxygen.oxygen());
    }

    /** Tests damage and immunity. */
    @Test
    void damageAndImmunity() {
        var oxygen = new DiveOxygen();
        assertFalse(oxygen.hit(0));
        assertTrue(oxygen.hit(20));
        assertEquals(80, oxygen.oxygen());
        assertFalse(oxygen.hit(20));
        oxygen.update(1);
        assertTrue(oxygen.hit(20));
        assertEquals(60, oxygen.oxygen());
    }

    /** Tests damage cannot go below zero. */
    @Test
    void damageCannotGoBelowZero() {
        var oxygen = new DiveOxygen();
        assertTrue(oxygen.hit(200));
        assertTrue(oxygen.dead());
        assertFalse(oxygen.hit(1));
    }

}
