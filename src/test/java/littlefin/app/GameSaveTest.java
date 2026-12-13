package littlefin.app;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Properties;
import java.nio.file.Files;
import littlefin.aquarium.Store;
import littlefin.aquarium.Tank;
/** Tests the behavior and boundary conditions of GameSave. */
class GameSaveTest {

    /**
     * Tests round trip backup and reset.
     *
     * @throws java.io.IOException if an input/output operation fails
     */
    @Test
    void roundTripBackupAndReset() throws java.io.IOException {
        assertTrue(System.getProperty("user.home").endsWith("littlefin-test-home"), "Run using Gradle isolated test home");
        GameSave.backupAndReset();
        var properties = new Properties();
        properties.setProperty("location", "RIVER");
        GameSave.save(properties);
        Store.save(new Tank[3]);
        assertTrue(GameSave.hasProgress());
        assertEquals("RIVER", GameSave.load().getProperty("location"));
        assertEquals(3, Store.load().length);
        GameSave.backupAndReset();
        assertFalse(GameSave.exists());
        try (var paths = Files.list(Store.PATH.getParent())) {
            assertTrue(paths.anyMatch(p -> p.getFileName().toString().startsWith("backup-") && Files.exists(p.resolve("progress-v1.properties")) && Files.exists(p.resolve("aquarium-v1.bin"))));
        }
    }

}
