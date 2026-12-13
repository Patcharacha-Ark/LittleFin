package littlefin.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the behavior and boundary conditions of GameConfig. */
class GameConfigTest {

    /** Tests clamp bounds and interior. */
    @Test
    void clampBoundsAndInterior() {
        assertEquals(0, GameConfig.clamp(-1, 0, 10), 1e-8);
        assertEquals(10, GameConfig.clamp(11, 0, 10), 1e-8);
        assertEquals(5, GameConfig.clamp(5, 0, 10), 1e-8);
        assertEquals(0, GameConfig.clamp(0, 0, 10), 1e-8);
    }

}
