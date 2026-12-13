package littlefin.entity;

import littlefin.config.GameConfig;

/** Represents the diver and controls movement within world boundaries. */
public final class Player {
   /** Horizontal position in world or local coordinates. */
   private double x;
   /** Vertical position in world or local coordinates. */
   private double y;
   /** Current movement or facing direction. */
   private int direction = 2;
   /** Whether the player is moving. */
   private boolean moving;

   /**
    * Creates a player with the supplied configuration.
    *
    * @param x horizontal coordinate
    * @param y vertical coordinate
    */
   public Player(double x, double y) {
      this.x = x;
      this.y = y;
   }

   /**
    * Returns the x.
    *
    * @return the horizontal world coordinate
    */
   public double getX() { return x; }
   /**
    * Returns the y.
    *
    * @return the vertical world coordinate
    */
   public double getY() { return y; }
   /**
    * Returns the direction.
    *
    * @return the direction result
    */
   public int getDirection() { return direction; }
   /**
    * Checks whether moving is active or true.
    *
    * @return true if the check succeeds; false otherwise
    */
   public boolean isMoving() { return moving; }

   /**
    * Updates the position.
    *
    * @param x horizontal coordinate
    * @param y vertical coordinate
    */
   public void setPosition(double x, double y) {
      this.x = GameConfig.clamp(x, PLAYER_MARGIN, GameConfig.WORLD_WIDTH - PLAYER_MARGIN);
      this.y = GameConfig.clamp(y, PLAYER_MARGIN, GameConfig.LAKEBED - PLAYER_MARGIN);
   }
   /**
    * Updates the direction.
    *
    * @param direction movement or facing direction
    */
   public void setDirection(int direction) { this.direction = Math.floorMod(direction, 8); }
   /**
    * Updates the moving.
    *
    * @param moving moving used by the operation
    */
   public void setMoving(boolean moving) { this.moving = moving; }
   /** Constant defining the player margin. */
   private static final double PLAYER_MARGIN = 36.0;

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param horizontalInput horizontal input used by the operation
    * @param verticalInput vertical input used by the operation
    * @param deltaTime elapsed time in seconds
    */
   public void update(int horizontalInput, int verticalInput, double deltaTime) {
      this.moving = horizontalInput != 0 || verticalInput != 0;
      if (this.moving) {
         double length = Math.hypot(horizontalInput, verticalInput);
         this.x = GameConfig.clamp(this.x + horizontalInput / length * GameConfig.SWIM_SPEED * deltaTime, PLAYER_MARGIN, GameConfig.WORLD_WIDTH - PLAYER_MARGIN);
         this.y = GameConfig.clamp(this.y + verticalInput / length * GameConfig.SWIM_SPEED * deltaTime, PLAYER_MARGIN, GameConfig.LAKEBED - PLAYER_MARGIN);
         this.direction = (int)Math.round(Math.atan2(verticalInput, horizontalInput) / (Math.PI / 4));
         this.direction = (this.direction + 8) % 8;
      }
   }
}
