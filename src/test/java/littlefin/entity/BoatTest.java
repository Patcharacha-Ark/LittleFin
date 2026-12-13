package littlefin.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the behavior and boundary conditions of Boat. */
class BoatTest {

    /** Tests moves and clamps. */
    @Test
    void movesAndClamps() {
        var boat = new Boat();
        boat.update(1, 1);
        assertEquals(940, boat.x, 1e-8);
        boat.update(1, 100);
        assertEquals(3720, boat.x, 1e-8);
        boat.update(-1, 100);
        assertEquals(120, boat.x, 1e-8);
        assertEquals(-1, boat.facing);
        boat.update(0, 1);
        assertEquals(120, boat.x, 1e-8);
    }

}
