package littlefin.graphics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the behavior and boundary conditions of Camera. */
class CameraTest {

    /** Tests snap to center. */
    @Test
    void snapToCenter() {
        var camera = new Camera(3840, 2400);
        camera.snap(1000, 800);
        assertEquals(360, camera.x, 1e-8);
        assertEquals(400, camera.y, 1e-8);
    }

    /** Tests clamps at edges. */
    @Test
    void clampsAtEdges() {
        var camera = new Camera(3840, 2400);
        camera.snap(-100, -100);
        assertEquals(0, camera.x, 1e-8);
        camera.snap(99999, 99999);
        assertEquals(2560, camera.x, 1e-8);
        assertEquals(1600, camera.y, 1e-8);
    }

    /** Tests smooth follow. */
    @Test
    void smoothFollow() {
        var camera = new Camera(3840, 2400);
        camera.follow(1000, 800, 0.1);
        assertTrue(camera.x > 0 && camera.x < 360);
        assertTrue(camera.y > 0 && camera.y < 400);
    }

}
