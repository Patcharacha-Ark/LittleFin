package littlefin.aquarium;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Serializes aquarium snapshots and persists tank data. */
public final class Store {
    /** Filesystem path used for persistent data. */
    public static final Path PATH = Path.of(System.getProperty("user.home"), ".littlefin", "aquarium-v1.bin");
    /** Constant defining the tank count. */
    private static final int TANK_COUNT = 3;
    /** Creates a store instance. */
    private Store() { }

    /**
     * Captures a copy of the current state for persistence or history.
     *
     * @param tanks array of aquarium slots
     * @return the snapshot result
     */
    public static byte[] snapshot(Tank[] tanks) {
        try (var bytes = new ByteArrayOutputStream(); var output = new ObjectOutputStream(bytes)) {
            output.writeObject(tanks);
            output.flush();
            return bytes.toByteArray();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Reconstructs a previous state from its snapshot.
     *
     * @param snapshot snapshot used by the operation
     * @return the reconstructed tank array
     */
    public static Tank[] restore(byte[] snapshot) {
        try (var input = new ObjectInputStream(new ByteArrayInputStream(snapshot))) {
            input.setObjectInputFilter(ObjectInputFilter.Config.createFilter(
                    "maxdepth=20;maxrefs=20000;maxarray=20000;littlefin.aquarium.*;java.base/*;!*"));
            Tank[] tanks = (Tank[]) input.readObject();
            if (tanks.length != TANK_COUNT) throw new IOException("Invalid tank count");
            return tanks;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException(exception);
        }
    }

    /**
     * Writes the current state to persistent storage.
     *
     * @param tanks array of aquarium slots
     * @throws IOException if an input/output operation fails
     */
    public static void save(Tank[] tanks) throws IOException {
        Files.createDirectories(PATH.getParent());
        Path temporary = PATH.resolveSibling("aquarium.tmp");
        Files.write(temporary, snapshot(tanks));
        Files.move(temporary, PATH, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Loads data from its configured source.
     *
     * @return the load result
     * @throws IOException if an input/output operation fails
     */
    public static Tank[] load() throws IOException {
        return Files.exists(PATH) ? restore(Files.readAllBytes(PATH)) : new Tank[TANK_COUNT];
    }
}
