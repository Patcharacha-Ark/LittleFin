package littlefin.aquarium;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import javafx.scene.input.KeyCode;
/** Tests the behavior and boundary conditions of RoomController. */
class RoomControllerTest {

    /** Tests walk and stop. */
    @Test
    void walkAndStop() {
        var room = new RoomController();
        room.press(KeyCode.D);
        room.update(0.2);
        assertTrue(room.getX() > 100);
        assertTrue(room.isWalking());
        room.stop();
        room.update(0.2);
        assertFalse(room.isWalking());
    }

    /** Tests sprint faster than walk. */
    @Test
    void sprintFasterThanWalk() {
        var walk = new RoomController();
        var run = new RoomController();
        walk.press(KeyCode.D);
        run.press(KeyCode.D);
        run.press(KeyCode.SHIFT);
        walk.update(0.5);
        run.update(0.5);
        assertTrue(run.getX() > walk.getX());
        assertTrue(run.isRunning());
    }

    /** Tests room bounds. */
    @Test
    void roomBounds() {
        var room = new RoomController();
        room.press(KeyCode.LEFT);
        room.press(KeyCode.UP);
        room.update(10);
        assertEquals(40, room.getX(), 1e-8);
        assertEquals(470, room.getY(), 1e-8);
    }

}
