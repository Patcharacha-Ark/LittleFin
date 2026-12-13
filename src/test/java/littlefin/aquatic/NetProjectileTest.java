package littlefin.aquatic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the behavior and boundary conditions of NetProjectile. */
class NetProjectileTest {

    /** Tests range is limited. */
    @Test
    void rangeIsLimited() {
        var shot = new NetProjectile(10, 20, 0);
        shot.update(10);
        assertEquals(660, shot.x, 1e-8);
        assertEquals(20, shot.y, 1e-8);
        assertEquals(0, shot.remaining, 1e-8);
    }

    /** Tests detects collision along path. */
    @Test
    void detectsCollisionAlongPath() {
        var shot = new NetProjectile(0, 0, 0);
        shot.update(0.1);
        assertEquals(40.0/85, shot.hitParameter(50, 0, 10), 1e-8);
        assertEquals(Double.POSITIVE_INFINITY, shot.hitParameter(50, 30, 10));
    }

    /** Tests initial overlap and stationary miss. */
    @Test
    void initialOverlapAndStationaryMiss() {
        var shot = new NetProjectile(0, 0, 0);
        assertEquals(0, shot.hitParameter(1, 0, 2), 1e-8);
        assertEquals(Double.POSITIVE_INFINITY, shot.hitParameter(20, 0, 2));
    }

    /** Tests direction down. */
    @Test
    void directionDown() {
        var shot = new NetProjectile(0, 0, 2);
        shot.update(0.1);
        assertEquals(0, shot.x, 1e-8);
        assertEquals(85, shot.y, 1e-8);
    }

}
