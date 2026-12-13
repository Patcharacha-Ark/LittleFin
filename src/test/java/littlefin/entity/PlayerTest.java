package littlefin.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import littlefin.config.GameConfig;
/** Tests the behavior and boundary conditions of Player. */
class PlayerTest {

    /** Tests idle. */
    @Test
    void idle() {
        var player = new Player(500, 500);
        player.update(0, 0, 1);
        assertFalse(player.isMoving());
        assertEquals(500, player.getX(), 1e-8);
    }

    /** Tests diagonal speed is normalized. */
    @Test
    void diagonalSpeedIsNormalized() {
        var player = new Player(500, 500);
        player.update(1, 1, 1);
        assertEquals(GameConfig.SWIM_SPEED, Math.hypot(player.getX()-500, player.getY()-500), 1e-8);
        assertEquals(1, player.getDirection());
        assertTrue(player.isMoving());
    }

    /** Tests movement and setter respect bounds. */
    @Test
    void movementAndSetterRespectBounds() {
        var player = new Player(500, 500);
        player.update(-1, -1, 100);
        assertEquals(36, player.getX(), 1e-8);
        assertEquals(36, player.getY(), 1e-8);
        player.setPosition(99999, 99999);
        assertEquals(GameConfig.WORLD_WIDTH-36, player.getX(), 1e-8);
        assertEquals(GameConfig.LAKEBED-36, player.getY(), 1e-8);
    }

    /** Tests direction wraps. */
    @Test
    void directionWraps() {
        var player = new Player(500, 500);
        player.setDirection(-1);
        assertEquals(7, player.getDirection());
        player.setDirection(8);
        assertEquals(0, player.getDirection());
    }

}
