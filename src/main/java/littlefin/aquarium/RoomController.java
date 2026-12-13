package littlefin.aquarium;

import java.util.EnumSet;
import java.util.Set;
import javafx.scene.input.KeyCode;
import static littlefin.config.GameConfig.clamp;

/** Controls keyboard input and movement of the avatar in the home scene. */
final class RoomController {
    /** Keys used by this room controller. */
    private final Set<KeyCode> keys = EnumSet.noneOf(KeyCode.class);
    /** playerX: Player x used by this room controller. playerY: Player y used by this room controller. */
    private double playerX = 100, playerY = 520;
    /** velocityX: Velocity x used by this room controller. velocityY: Velocity y used by this room controller. */
    private double velocityX, velocityY;
    /** walking: Whether walking is active or enabled. running: Whether running is active or enabled. */
    private boolean walking, running;
    /** Current facing direction. */
    private int facing = 2;
    /** WALK_SPEED: Constant defining the walk speed. RUN_SPEED: Constant defining the run speed. */
    private static final double WALK_SPEED = 190, RUN_SPEED = 350;
    /** ACCEL: Constant defining the accel. BRAKE: Constant defining the brake. */
    private static final double ACCEL = 1800, BRAKE = 2400;
    /** MIN_X: Constant defining the min x. MAX_X: Constant defining the max x. MIN_Y: Constant defining the min y. MAX_Y: Constant defining the max y. */
    private static final double MIN_X = 40, MAX_X = 1160, MIN_Y = 470, MAX_Y = 610;
    /**
     * Handles a pointer or key press in the current controller.
     *
     * @param key keyboard key to inspect
     */
    void press(KeyCode key) { keys.add(key); }
    /**
     * Performs the release operation.
     *
     * @param key keyboard key to inspect
     */
    void release(KeyCode key) { keys.remove(key); }
    /** Clears room movement keys. */
    void clearKeys() { keys.clear(); }
    /**
     * Returns the x.
     *
     * @return the horizontal world coordinate
     */
    double getX() { return playerX; }
    /**
     * Returns the y.
     *
     * @return the vertical world coordinate
     */
    double getY() { return playerY; }
    /**
     * Checks whether walking is active or true.
     *
     * @return true if the check succeeds; false otherwise
     */
    boolean isWalking() { return walking; }
    /**
     * Checks whether running is active or true.
     *
     * @return true if the check succeeds; false otherwise
     */
    boolean isRunning() { return running; }
    /**
     * Returns the facing.
     *
     * @return the facing result
     */
    int getFacing() { return facing; }
 /**
  * Checks whether the specified input key is currently held.
  *
  * @param a lower bound or first value
  * @param b upper bound or second value
  * @return true if the check succeeds; false otherwise
  */
 private boolean down(
         KeyCode a,
         KeyCode b
 ) {
  return keys.contains(a) || keys.contains(b);
 }

 /** Stops the active operation and releases its associated resources. */
 void stop() {

  keys.clear();

  velocityX = 0;
  velocityY = 0;

  walking = false;
  running = false;
 }

 /**
  * Advances the simulation or component state for the elapsed frame time.
  *
  * @param deltaTime elapsed time in seconds
  */
 void update(double deltaTime) {

  double horizontalInput =
          (down(
                  KeyCode.D,
                  KeyCode.RIGHT
          ) ? 1 : 0)
                  -
                  (down(
                          KeyCode.A,
                          KeyCode.LEFT
                  ) ? 1 : 0);

  double verticalInput =
          (down(
                  KeyCode.S,
                  KeyCode.DOWN
          ) ? 1 : 0)
                  -
                  (down(
                          KeyCode.W,
                          KeyCode.UP
                  ) ? 1 : 0);

  double inputMagnitude = Math.hypot(horizontalInput, verticalInput);

  boolean sprint = keys.contains(
          KeyCode.SHIFT
  );

  if (inputMagnitude > 0) {

   horizontalInput /= inputMagnitude;
   verticalInput /= inputMagnitude;

   facing = Math.floorMod(
           (int) Math.round(
                   Math.atan2(verticalInput, horizontalInput) / (Math.PI / 4)
           ),
           8
   );
  }

  double speed = sprint ? RUN_SPEED : WALK_SPEED;

  double targetVelocityX = horizontalInput * speed;
  double targetVelocityY = verticalInput * speed;

  double velocityDifferenceX = targetVelocityX - velocityX;
  double velocityDifferenceY = targetVelocityY - velocityY;

  double delta = Math.hypot(velocityDifferenceX, velocityDifferenceY);
  double step = (inputMagnitude > 0 ? ACCEL : BRAKE) * deltaTime;

  if (delta <= step) {
   velocityX = targetVelocityX;
   velocityY = targetVelocityY;
  } else {
   velocityX += velocityDifferenceX / delta * step;
   velocityY += velocityDifferenceY / delta * step;
  }

  double oldX = playerX;
  double oldY = playerY;

  playerX = clamp(
          playerX + velocityX * deltaTime,
          MIN_X,
          MAX_X
  );

  playerY = clamp(
          playerY + velocityY * deltaTime,
          MIN_Y,
          MAX_Y
  );

  if (playerX == MIN_X || playerX == MAX_X) {
   velocityX = 0;
  }

  if (playerY == MIN_Y || playerY == MAX_Y) {
   velocityY = 0;
  }

  walking = deltaTime > 0
          && Math.hypot(
          playerX - oldX,
          playerY - oldY
  ) / deltaTime > 8;

  running = walking
          && Math.hypot(velocityX, velocityY)
          > WALK_SPEED + 20;
 }
}
