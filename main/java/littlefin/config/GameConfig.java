package littlefin.config;

public final class GameConfig {
   public static final int WIDTH = 1280;
   public static final int HEIGHT = 800;
   public static final int WORLD_WIDTH = 3840;
   public static final int SURFACE_HEIGHT = 800;
   public static final int UNDERWATER_HEIGHT = 2400;
   public static final int WATERLINE = 520;
   public static final int LAKEBED = 2130;
   public static final double BOAT_OFFSET_Y = 140.0;
   public static final double BOAT_Y = 660.0;
   public static final double BOAT_SPEED = 300.0;
   public static final double SWIM_SPEED = 240.0;
   public static final double FADE_SECONDS = 0.35;
   public static final double SPAWN_DEPTH = 100.0;
   public static final double RETURN_DEPTH = 110.0;

   private GameConfig() {
   }

   public static double clamp(double v, double min, double max) {
      return Math.max(min, Math.min(max, v));
   }
}
