package littlefin.config;

/** Defines shared game dimensions, movement settings and boundary utilities. */
public final class GameConfig {
   /** Logical viewport width in pixels. */
   public static final int WIDTH = 1280;
   /** Logical viewport height in pixels. */
   public static final int HEIGHT = 800;
   /** Horizontal extent of the game world in pixels. */
   public static final int WORLD_WIDTH = 3840;
   /** Height of the surface world in pixels. */
   public static final int SURFACE_HEIGHT = 800;
   /** Height of the underwater world in pixels. */
   public static final int UNDERWATER_HEIGHT = 2400;
   /** Vertical coordinate of the water surface. */
   public static final int WATERLINE = 520;
   /** Shared seabed boundary in world coordinates. */
   public static final int LAKEBED = 2220;
   /** Constant defining the boat offset y. */
   public static final double BOAT_OFFSET_Y = 140.0;
   /** Constant defining the boat y. */
   public static final double BOAT_Y = 660.0;
   /** Constant defining the boat speed. */
   public static final double BOAT_SPEED = 300.0;
   /** Constant defining the swim speed. */
   public static final double SWIM_SPEED = 240.0;
   /** Constant defining the fade seconds. */
   public static final double FADE_SECONDS = 0.35;
   /** Initial diving depth. */
   public static final double SPAWN_DEPTH = 100.0;
   /** Maximum depth from which the diver may return to the boat. */
   public static final double RETURN_DEPTH = 110.0;

   /** Creates a game config instance. */
   private GameConfig() {
   }

   /**
    * Restricts a numeric value to the supplied inclusive bounds.
    *
    * @param v v used by the operation
    * @param min min used by the operation
    * @param max max used by the operation
    * @return the value constrained to the supplied bounds
    */
   public static double clamp(double v, double min, double max) {
      return Math.max(min, Math.min(max, v));
   }
}
