package littlefin.app;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import littlefin.aquarium.Store;

/** Reads, writes and backs up persistent game progress. */
public final class GameSave {
    /** Filesystem path used for persistent data. */
    private static final Path PATH = Store.PATH.resolveSibling("progress-v1.properties");
    /** Creates a game save instance. */
    private GameSave() {}
    /**
     * Checks whether a regular progress file exists.
     *
     * @return true if the check succeeds; false otherwise
     */
    public static boolean hasProgress() { return Files.isRegularFile(PATH); }
    /**
     * Checks whether game progress or aquarium data exists.
     *
     * @return true if the check succeeds; false otherwise
     */
    public static boolean exists() { return hasProgress() || Files.isRegularFile(Store.PATH); }
    /**
     * Loads data from its configured source.
     *
     * @return the load result
     * @throws IOException if an input/output operation fails
     */
    public static Properties load() throws IOException {
        Properties p = new Properties();
        try (var in = Files.newInputStream(PATH)) { p.load(in); }
        return p;
    }
    /**
     * Writes the current state to persistent storage.
     *
     * @param p properties containing saved game progress
     * @throws IOException if an input/output operation fails
     */
    public static void save(Properties p) throws IOException {
        Files.createDirectories(PATH.getParent());
        Path tmp = PATH.resolveSibling("progress.tmp");
        try (var out = Files.newOutputStream(tmp)) { p.store(out, "LittleFin progress"); }
        Files.move(tmp, PATH, StandardCopyOption.REPLACE_EXISTING);
    }
    /**
     * Moves existing save files to a backup directory.
     *
     * @throws IOException if an input/output operation fails
     */
    public static void backupAndReset() throws IOException {
        if (!exists()) return;
        Path backup = Files.createTempDirectory(PATH.getParent(), "backup-");
        for (Path file : new Path[]{PATH, Store.PATH})
            if (Files.exists(file)) Files.copy(file, backup.resolve(file.getFileName()));
        for (Path file : new Path[]{PATH, Store.PATH}) Files.deleteIfExists(file);
    }
}
