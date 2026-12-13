package littlefin.aquatic;

import littlefin.config.GameConfig;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Consumer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import littlefin.audio.SoundManager;
import littlefin.core.InputManager;
import littlefin.entity.Player;
import littlefin.graphics.Camera;
import littlefin.world.Location;


/** Coordinates oxygen, weapons, capture, projectiles and diving feedback. */
public final class DiveSession {
   /** Constant defining the hand net offset. */
   private static final double HAND_NET_OFFSET = 75.0;
   /** Constant defining the hand net range. */
   private static final double HAND_NET_RANGE = 115.0;
   /** Constant defining the net hit padding. */
   private static final double NET_HIT_PADDING = 14.0;
   /** Constant defining the test all times. */
   public static final boolean TEST_ALL_TIMES = true;
   /** Aquatic used by this dive session. */
   private final AquaticManager aquatic;
   /** Box used by this dive session. */
   private final CatchBox box;
   /** Current health or oxygen state of the simulated object. */
   private final DiveOxygen health = new DiveOxygen();
   /** Shots used by this dive session. */
   private final List<NetProjectile> shots = new ArrayList<>();
   /** Hand used by this dive session. */
   private final Weapon hand = new HandNet();
   /** Gun used by this dive session. */
   private final Weapon gun = new NetGun();
   /** Currently selected object or weapon. */
   private Weapon selected = this.hand;
   /** Configured or currently selected time of activity. */
   private final ActiveTime activeTime;
   /** Cooldown used by this dive session. */
   private double cooldown;
   /** Notice time used by this dive session. */
   private double noticeTime;
   /** Swing time used by this dive session. */
   private double swingTime;
   /** Swing x used by this dive session. */
   private double swingX;
   /** Swing y used by this dive session. */
   private double swingY;
   /** Notice used by this dive session. */
   private String notice = "";
   /** Whether show box is active or enabled. */
   private boolean showBox;
   /** Discovery recorder used by this dive session. */
   private final Consumer<AquaticSpecies> discoveryRecorder;

   /**
    * Creates a dive session with the supplied configuration.
    *
    * @param location destination or habitat to use
    * @param spawnX horizontal reference position for spawning
    * @param box inventory box used by the operation
    * @param activeTime current time-of-day setting
    * @param timeProvider function returning the appearance time for a species
    * @param discoveryRecorder callback invoked when a species is discovered
    */
   public DiveSession(
           Location location,
           double spawnX,
           CatchBox box,
           ActiveTime activeTime,
           Function<AquaticSpecies, ActiveTime> timeProvider,
           Consumer<AquaticSpecies> discoveryRecorder) {

      this.box = box;
      this.activeTime = activeTime;
      this.discoveryRecorder = discoveryRecorder;

      this.aquatic = new AquaticManager(
              location,
              activeTime,
              false,
              spawnX,
              timeProvider
      );
   }

   /**
    * Checks whether the tracked oxygen or health has been exhausted.
    *
    * @return true if the check succeeds; false otherwise
    */
   public boolean dead() {
      return this.health.dead();
   }
   /**
    * Returns the current oxygen.
    *
    * @return the current oxygen level
    */
   public int oxygen() {
      return this.health.oxygen();
   }

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param deltaTime elapsed time in seconds
    * @param player player participating in the operation
    * @param input input manager providing keyboard and mouse state
    */
   public void update(double deltaTime, Player player, InputManager input) {
      this.health.update(deltaTime);
      this.cooldown = Math.max(0.0, this.cooldown - deltaTime);
      this.noticeTime = Math.max(0.0, this.noticeTime - deltaTime);
      this.swingTime = Math.max(0.0, this.swingTime - deltaTime);
      if (input.tap(KeyCode.DIGIT1)) {
         this.selected = this.hand;
      }

      if (input.tap(KeyCode.DIGIT2)) {
         this.selected = this.gun;
      }

      if (input.tap(KeyCode.B)) {
         this.showBox = !this.showBox;
      }

      if (input.tap(KeyCode.F) && this.cooldown <= 0.0 && !this.health.dead()) {
         this.selected.use(this, player);
         this.cooldown = this.selected.cooldown();
      }

      Iterator<NetProjectile> projectiles = this.shots.iterator();

      while (projectiles.hasNext()) {
         NetProjectile shot = projectiles.next();
         shot.update(deltaTime);
         AquaticEntity target = null;
         double best = Double.POSITIVE_INFINITY;

         for (AquaticEntity e : this.aquatic.entities()) {
            if (!e.isCaught()) {
               double t = shot.hitParameter(e.x(), e.y(), e.radius() + NET_HIT_PADDING);
               if (t < best) {
                  best = t;
                  target = e;
               }
            }
         }

         if (target != null) {
            this.tryCapture(target, WeaponType.NET_GUN);
            projectiles.remove();
         } else if (shot.remaining <= 0.0 || shot.x < 0.0 || shot.x > GameConfig.WORLD_WIDTH || shot.y < 0.0 || shot.y > GameConfig.LAKEBED) {
            projectiles.remove();
         }
      }

      this.aquatic.update(deltaTime, player, this.health);
   }

   /**
    * Performs a short-range hand-net capture attempt in the facing direction.
    *
    * @param player player participating in the operation
    */
   public void swing(Player player) {
      double a = player.getDirection() * Math.PI / 4.0;
      double dx = Math.cos(a);
      double dy = Math.sin(a);
      this.swingX = player.getX() + dx * HAND_NET_OFFSET;
      this.swingY = player.getY() + dy * HAND_NET_OFFSET;
      this.swingTime = 0.2;
      AquaticEntity target = null;
      double best = Double.POSITIVE_INFINITY;

      for (AquaticEntity e : this.aquatic.entities()) {
         if (!e.isCaught()) {
            double offsetX = e.x() - player.getX();
            double offsetY = e.y() - player.getY();
            double distance = Math.hypot(offsetX, offsetY);
            if (distance <= HAND_NET_RANGE + e.radius() && offsetX * dx + offsetY * dy >= -e.radius() && distance < best) {
               target = e;
               best = distance;
            }
         }
      }

      if (target == null) {
         this.message("No target in net range");
      } else {
         this.tryCapture(target, WeaponType.HAND_NET);
      }
   }

   /**
    * Creates a net projectile at the diver position and facing direction.
    *
    * @param player player participating in the operation
    */
   public void shoot(Player player) {
      this.shots.add(new NetProjectile(player.getX(), player.getY(), player.getDirection()));
   }


   /**
    * Checks the weapon and available inventory capacity before recording a capture.
    *
    * @param e aquatic entity targeted by the capture attempt
    * @param type weapon or category used in the operation
    */
   private void tryCapture(AquaticEntity e, WeaponType type) {
      if (!e.canBeCaughtBy(type)) {
         this.message(
                 e.species.requiredWeapon() == WeaponType.NET_GUN
                         ? "Dangerous! Use the net gun"
                         : "Use the hand net"
         );

      } else if (!this.box.add(e.species)) {
         this.message("Box is full");

      } else {
         // Play only after a successful catch.
         SoundManager.play("net");

         this.discoveryRecorder.accept(e.species);
         e.capture();
         this.message("Caught: " + e.species.displayName);
      }
   }


   /**
    * Sets temporary capture feedback text.
    *
    * @param s value supplied to the operation
    */
   private void message(String s) {
      this.notice = s;
      this.noticeTime = 2.2;
   }
   /**
    * Renders the catch message for the current state.
    *
    * @param g graphics context used for drawing
    * @param c camera supplying the viewport offset
    * @param player player participating in the operation
    */
   private void renderCatchMessage(GraphicsContext g, Camera c, Player player) {

      if (this.noticeTime <= 0.0) {
         return;
      }

      double x = player.getX() - c.x;
      double y = player.getY() - c.y - 100.0;

      g.save();

      g.setFont(Font.font("Arial", 20));
      g.setTextAlign(javafx.scene.text.TextAlignment.CENTER);

      g.setFill(Color.rgb(0, 0, 0, 0.7));
      g.fillRoundRect(x - 130, y - 25, 260, 40, 12, 12);

      g.setFill(Color.LIGHTGREEN);
      g.fillText(this.notice, x, y);

      g.restore();
   }

   /**
    * Renders the world for the current state.
    *
    * @param g graphics context used for drawing
    * @param c camera supplying the viewport offset
    */
   public void renderWorld(GraphicsContext g, Camera c) {
      this.aquatic.render(g, c);
   }

   /**
    * Renders the effects for the current state.
    *
    * @param g graphics context used for drawing
    * @param c camera supplying the viewport offset
    * @param pl player whose state is used
    */
   public void renderEffects(GraphicsContext g, Camera c,Player pl) {
      g.save();
      g.setStroke(Color.BEIGE);
      g.setLineWidth(3.0);

      for (NetProjectile projectile : this.shots) {
         double x = projectile.x - c.x;
         double y = projectile.y - c.y;
         g.strokeOval(x - 14.0, y - 14.0, 28.0, 28.0);
         g.strokeLine(x - 10.0, y - 10.0, x + 10.0, y + 10.0);
         g.strokeLine(x + 10.0, y - 10.0, x - 10.0, y + 10.0);
      }

      if (this.swingTime > 0.0) {
         double x = this.swingX - c.x;
         double y = this.swingY - c.y;
         g.strokeOval(x - 40.0, y - 40.0, 80.0, 80.0);
         g.strokeLine(x - 28.0, y - 28.0, x + 28.0, y + 28.0);
         g.strokeLine(x + 28.0, y - 28.0, x - 28.0, y + 28.0);
      }
      this.renderCatchMessage(g, c, pl);
      g.restore();
   }

   /**
    * Renders the hud for the current state.
    *
    * @param g graphics context used for drawing
    */
   public void renderHud(GraphicsContext g) {
      g.save();
      g.setFont(Font.font(16.0));
      double x = 20.0;
      double y = 710.0;
      g.setFill(Color.rgb(12, 30, 40, 0.85));
      g.fillRoundRect(x, y, 425.0, 70.0, 12.0, 12.0);
      g.setFill(Color.DARKSLATEGRAY);
      g.fillRoundRect(x + 12.0, y + 12.0, 155.0, 14.0, 5.0, 5.0);
      g.setFill(Color.SALMON);
      g.fillRoundRect(x + 12.0, y + 12.0, 155 * this.health.oxygen() / 100.0, 14.0, 5.0, 5.0);
      g.setFill(Color.WHITE);
      g.fillText("Oxygen " + this.health.oxygen() + " / 100", x + 180.0, y + 25.0);
      g.fillText("Diving Box " + this.box.size() + "/10  |  " + this.activeTime, x + 12.0, y + 52.0);
      g.setFill(Color.rgb(12, 30, 40, 0.85));
      g.fillRoundRect(460.0, y, 500.0, 70.0, 12.0, 12.0);
      g.setFill(Color.WHITE);
      g.fillText("1 Hand Net   |   2 Net Gun   |   F Use   |   B Box", 472.0, y + 25.0);
      g.fillText("Equipped: " + this.selected.type() + (this.cooldown > 0.0 ? String.format("  %.1fs", this.cooldown) : "  READY"), 472.0, y + 52.0);
      if (this.noticeTime > 0.0) {
         g.setFill(Color.rgb(12, 30, 40, 0.88));
         g.fillRoundRect(430.0, 655.0, 420.0, 38.0, 10.0, 10.0);
         g.setFill(Color.WHITE);
         g.fillText(this.notice, 445.0, 680.0);
      }

      if (this.showBox) {
         g.setFill(Color.rgb(12, 30, 40, 0.95));
         g.fillRoundRect(40.0, 80.0, 520.0, 580.0, 12.0, 12.0);
         g.setFill(Color.WHITE);
         g.fillText("CATCH BOX  •  B to close", 60.0, 110.0);
         int i = 0;

         for (Entry<AquaticSpecies, Integer> entry : this.box.items().entrySet()) {
            if (entry.getValue() <= 0) {
               continue;
            }

            int col = i / 23;
            int row = i % 23;

            g.fillText(entry.getKey().displayName + " x" + entry.getValue(),
                    60 + col * 250, 140 + row * 21);

            i++;
         }

         if (i == 0) {
            g.fillText("Empty", 60.0, 140.0);
         }
      }

      g.restore();
   }
}
