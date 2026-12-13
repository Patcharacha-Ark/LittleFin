package littlefin.app;

/** Entry point for the executable JAR (not a JavaFX Application subclass). */
public final class Launcher {
    /** Creates a launcher instance. */
    private Launcher() { }
    /**
     * Launches the application from the command line.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
