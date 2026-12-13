package littlefin.aquatic;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import littlefin.config.GameConfig;
import littlefin.entity.Player;
import littlefin.graphics.Assets;
import littlefin.graphics.Camera;

/** Provides shared state, movement, capture and rendering for aquatic entities. */
public abstract class AquaticEntity implements Catchable, Tankable {

   /** Horizontal extent of the game world in pixels. */
   private static final double WORLD_WIDTH = GameConfig.WORLD_WIDTH;
   /** World-space vertical coordinate of the seabed. */
   private static final double SEABED_Y = GameConfig.LAKEBED;

   /** Species metadata associated with this entity. */
   public final AquaticSpecies species;

   /** Horizontal position in world or local coordinates. */
   protected double x;
   /** Vertical position in world or local coordinates. */
   protected double y;
   /** Preferred vertical position of the aquatic entity. */
   protected double homeY;
   /** Elapsed simulation time in seconds. */
   protected double age;
   /** Horizontal velocity. */
   protected double vx;
   /** Vertical velocity. */
   protected double vy;
   /** Whether the sprite faces right. */
   protected boolean right;

   /** Whether the entity has been captured. */
   private boolean caught;
   /** Image used to render the entity. */
   private final Image sprite;

   /** Phase offset used to vary animation or movement. */
   protected final double phase;

   /**
    * Creates an aquatic entity with the supplied configuration.
    *
    * @param species aquatic species involved in the operation
    * @param x horizontal coordinate
    * @param y vertical coordinate
    * @param phase initial animation or movement phase
    */
   protected AquaticEntity(
           AquaticSpecies species,
           double x,
           double y,
           double phase) {

      this.species = species;
      this.x = x;
      this.y = y;
      this.homeY = y;
      this.phase = phase;

      if (isGrounded()) {
         this.y = groundCenterY();
         this.homeY = this.y;
      }

      this.right = Math.cos(phase) >= 0.0;
      this.sprite = Assets.image(species.spritePath());
   }

   /**
    * Checks whether the species uses a bottom-dwelling or stationary movement pattern.
    *
    * @return true if the check succeeds; false otherwise
    */
   private boolean isGrounded() {
      return species.movement == Movement.BOTTOM_DWELLING
              || species.movement == Movement.STATIONARY;
   }

   /**
    * Calculates the vertical center of an entity aligned with the seabed.
    *
    * @return the vertical center coordinate at the seabed
    */
   private double groundCenterY() {
      return SEABED_Y - species.size / 2.0;
   }

   /**
    * Returns the current x.
    *
    * @return the horizontal world coordinate
    */
   public double x() {
      return this.x;
   }

   /**
    * Returns the current y.
    *
    * @return the vertical world coordinate
    */
   public double y() {
      return this.y;
   }

   /**
    * Returns the radius used for entity proximity or capture checks.
    *
    * @return the collision or capture radius in world units
    */
   public double radius() {
      return species.size * 0.35;
   }

   /**
    * Calculates the Euclidean distance from the entity to the supplied point.
    *
    * @param px horizontal coordinate of the reference point
    * @param py vertical coordinate of the reference point
    * @return the distance to the supplied point
    */
   public double distance(double px, double py) {
      return Math.hypot(px - x, py - y);
   }

   /**
    * Checks whether the entity has already been captured.
    *
    * @return true if the check succeeds; false otherwise
    */
   @Override
   public boolean isCaught() {
      return caught;
   }

   /** Marks the entity as captured. */
   @Override
   public void capture() {
      caught = true;
   }

   /**
    * Checks whether the selected weapon may capture this entity.
    *
    * @param weapon weapon type to check
    * @return true if the check succeeds; false otherwise
    */
   @Override
   public boolean canBeCaughtBy(WeaponType weapon) {
      return !caught && species.requiredWeapon() == weapon;
   }

   /**
    * Returns the aquarium capacity units occupied by the entity.
    *
    * @return the number of aquarium capacity units required
    */
   @Override
   public int getTankSpace() {
      return species.size >= 140.0
              ? 3
              : (species.size >= 95.0 ? 2 : 1);
   }

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param dt elapsed time in seconds
    * @param player player participating in the operation
    * @param health oxygen or health tracker affected by the operation
    */
   public abstract void update(
           double dt,
           Player player,
           DiveOxygen health
   );

   /**
    * Updates the position and movement state according to the supplied inputs.
    *
    * @param dt elapsed time in seconds
    * @param player player participating in the operation
    * @param health oxygen or health tracker affected by the operation
    * @param bottom whether to constrain movement to the seabed
    */
   protected void move(
           double dt,
           Player player,
           DiveOxygen health,
           boolean bottom) {

      if (caught) {
         return;
      }

      bottom = bottom || isGrounded();
      age += dt;

      double speed = species.speed;

      double dx = player.getX() - x;
      double dy = player.getY() - y;
      double distance = Math.hypot(dx, dy);

      double targetVX = right ? speed : -speed;
      double targetVY = 0.0;

      switch (species.movement) {

         case NORMAL:
            targetVY = Math.sin(age * 1.7 + phase)
                    * speed * 0.22;
            break;

         case SCHOOLING:
            targetVX = (right ? 1 : -1) * speed
                    * (0.8 + 0.2 * Math.sin(age + phase));

            targetVY = Math.sin(age * 1.2 + phase)
                    * speed * 0.16;
            break;

         case ERRATIC:
            targetVX = (right ? 1 : -1) * speed
                    * (0.65 + 0.35
                    * Math.sin(age * 3.0 + phase));

            targetVY = Math.sin(age * 4.0 + phase)
                    * speed * 0.48;
            break;

         case SLOW_GLIDE:
            targetVY = Math.sin(age * 0.75 + phase)
                    * speed * 0.1;
            break;

         case HOVER:
            targetVX *= 0.4;

            targetVY = Math.sin(age * 2.0 + phase)
                    * speed * 0.4;
            break;

         case BOTTOM_DWELLING:
            targetVY = 0.0;
            break;

         case STATIONARY:
            targetVX = 0.0;
            targetVY = 0.0;
            break;
      }

      // Keep swimming fish near their preferred depth.
      if (!bottom) {
         targetVY += GameConfig.clamp(
                 (homeY - y) * 0.45,
                 -speed * 0.35,
                 speed * 0.35
         );
      }

      // Skittish creatures move away from the player.
      if (species.temperament == Temperament.SKITTISH
              && distance < 175.0
              && distance > 0.0) {

         targetVX = -dx / distance * speed * 1.5;
         targetVY = -dy / distance * speed * 1.1;
      }

      // Aggressive creatures move toward the player.
      if (species.temperament == Temperament.AGGRESSIVE
              && distance < 240.0
              && distance > 0.0
              && speed > 0.0) {

         targetVX = dx / distance * speed * 1.35;
         targetVY = dy / distance * speed * 1.35;
      }

      // Prevent grounded creatures from floating.
      if (bottom) {
         targetVY = 0.0;
         vy = 0.0;
         y = groundCenterY();
         homeY = y;
      }

      double smoothing = 1.0 - Math.exp(-7.0 * dt);

      vx += (targetVX - vx) * smoothing;
      vy += (targetVY - vy) * smoothing;

      double halfSize = species.size / 2.0;

      x += vx * dt;
      y += vy * dt;

      // Horizontal world boundaries.
      if (x < halfSize) {

         x = halfSize;
         right = true;
         vx = Math.abs(vx);

      } else if (x > WORLD_WIDTH - halfSize) {

         x = WORLD_WIDTH - halfSize;
         right = false;
         vx = -Math.abs(vx);

      } else if (Math.abs(vx) > 2.0) {

         right = vx > 0.0;
      }

      double minDepth = Math.max(
              halfSize,
              SEABED_Y * species.minDepth
      );

      double maxDepth = bottom
              ? groundCenterY()
              : Math.min(
              SEABED_Y - halfSize,
              SEABED_Y * species.maxDepth
      );

      // Lock bottom-dwelling creatures to the seabed.
      if (bottom) {

         y = groundCenterY();
         homeY = y;

      } else {

         y = GameConfig.clamp(
                 y,
                 Math.min(minDepth, maxDepth),
                 maxDepth
         );
      }

      // Damage the player when an aggressive creature is nearby.
      if (species.temperament == Temperament.AGGRESSIVE
              && distance(player.getX(), player.getY())
              < radius() + 42.0) {

         health.hit(species.damage);
      }
   }

   /**
    * Draws the current state to the supplied graphics context.
    *
    * @param g graphics context used for drawing
    * @param camera camera supplying the viewport offset
    */
   public void render(GraphicsContext g, Camera camera) {

      if (caught) {
         return;
      }

      double screenX = x - camera.x;
      double screenY = y - camera.y;

      double size = species.size;

      // Skip entities outside the visible screen.
      if (screenX < -size
              || screenX > 1280.0 + size
              || screenY < -size
              || screenY > 800.0 + size) {

         return;
      }

      g.save();

      g.translate(screenX, screenY);

      if (!right) {
         g.scale(-1.0, 1.0);
      }

      g.setImageSmoothing(false);

      if (sprite != null
              && !sprite.isError()
              && sprite.getWidth() > 0.0
              && sprite.getHeight() > 0.0) {

         double scale = size / Math.max(
                 sprite.getWidth(),
                 sprite.getHeight()
         );

         double width = sprite.getWidth() * scale;
         double height = sprite.getHeight() * scale;

         // Align grounded sprites with the seabed.
         double drawY = isGrounded()
                 ? size / 2.0 - height
                 : -height / 2.0;

         g.drawImage(
                 sprite,
                 -width / 2.0,
                 drawY,
                 width,
                 height
         );

      } else {

         // Fallback rendering when the sprite is unavailable.
         g.setFill(Color.hsb(
                 (species.ordinal() * 47 + 25) % 360,
                 0.55,
                 0.9
         ));

         if (isGrounded()) {
            g.translate(0, size * 0.12);
         }

         g.fillOval(
                 -size * 0.38,
                 -size * 0.23,
                 size * 0.76,
                 size * 0.46
         );

         if (!species.creature) {

            g.fillPolygon(
                    new double[]{
                            -size * 0.25,
                            -size * 0.5,
                            -size * 0.5
                    },
                    new double[]{
                            0.0,
                            -size * 0.24,
                            size * 0.24
                    },
                    3
            );

         } else {

            for (int i = 0; i < 3; i++) {

               g.strokeLine(
                       -size * 0.28 + i * size * 0.23,
                       size * 0.12,
                       -size * 0.35 + i * size * 0.23,
                       size * 0.38
               );
            }
         }

         g.setFill(Color.BLACK);

         g.fillOval(
                 size * 0.19,
                 -size * 0.08,
                 size * 0.07,
                 size * 0.07
         );
      }

      g.restore();

      // Display an alert above aggressive creatures.
      if (species.temperament == Temperament.AGGRESSIVE) {

         g.setFill(Color.SALMON);

         g.fillText(
                 "!",
                 screenX - 3.0,
                 screenY - size * 0.45 - 5.0
         );
      }
   }
}