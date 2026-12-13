package littlefin.aquatic;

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
import littlefin.core.InputManager;
import littlefin.entity.Player;
import littlefin.graphics.Camera;
import littlefin.world.Location;


public final class DiveSession {
   public static final boolean TEST_ALL_TIMES = true;
   private final AquaticManager aquatic;
   private final CatchBox box;
   private final DiveOxygen health = new DiveOxygen();
   private final List<NetProjectile> shots = new ArrayList<>();
   private final Weapon hand = new HandNet();
   private final Weapon gun = new NetGun();
   private Weapon selected = this.hand;
   private final ActiveTime activeTime;
   private double cooldown;
   private double noticeTime;
   private double swingTime;
   private double swingX;
   private double swingY;
   private String notice = "";
   private boolean showBox;
   private final Consumer<AquaticSpecies> discoveryRecorder;

   public DiveSession(
           Location location,
           double spawnX,
           CatchBox box,
           ActiveTime activeTime,
           java.util.function.Function<AquaticSpecies, ActiveTime> timeProvider,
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

   public boolean dead() {
      return this.health.dead();
   }
   public int oxygen() {
      return this.health.oxygen();
   }

   public void update(double dt, Player p, InputManager input) {
      this.health.update(dt);
      this.cooldown = Math.max(0.0, this.cooldown - dt);
      this.noticeTime = Math.max(0.0, this.noticeTime - dt);
      this.swingTime = Math.max(0.0, this.swingTime - dt);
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
         this.selected.use(this, p);
         this.cooldown = this.selected.cooldown();
      }

      Iterator<NetProjectile> it = this.shots.iterator();

      while (it.hasNext()) {
         NetProjectile shot = it.next();
         shot.update(dt);
         AquaticEntity target = null;
         double best = Double.POSITIVE_INFINITY;

         for (AquaticEntity e : this.aquatic.entities()) {
            if (!e.isCaught()) {
               double t = shot.hitParameter(e.x(), e.y(), e.radius() + 14.0);
               if (t < best) {
                  best = t;
                  target = e;
               }
            }
         }

         if (target != null) {
            this.tryCapture(target, WeaponType.NET_GUN);
            it.remove();
         } else if (shot.remaining <= 0.0 || shot.x < 0.0 || shot.x > 3840.0 || shot.y < 0.0 || shot.y > 2130.0) {
            it.remove();
         }
      }

      this.aquatic.update(dt, p, this.health);
   }

   public void swing(Player p) {
      double a = p.direction * Math.PI / 4.0;
      double dx = Math.cos(a);
      double dy = Math.sin(a);
      this.swingX = p.x + dx * 75.0;
      this.swingY = p.y + dy * 75.0;
      this.swingTime = 0.2;
      AquaticEntity target = null;
      double best = Double.POSITIVE_INFINITY;

      for (AquaticEntity e : this.aquatic.entities()) {
         if (!e.isCaught()) {
            double ex = e.x() - p.x;
            double ey = e.y() - p.y;
            double dist = Math.hypot(ex, ey);
            if (dist <= 115.0 + e.radius() && ex * dx + ey * dy >= -e.radius() && dist < best) {
               target = e;
               best = dist;
            }
         }
      }

      if (target == null) {
         this.message("No target in net range");
      } else {
         this.tryCapture(target, WeaponType.HAND_NET);
      }
   }

   public void shoot(Player p) {
      this.shots.add(new NetProjectile(p.x, p.y, p.direction));
   }

   private void tryCapture(AquaticEntity e, WeaponType type) {
      if (!e.canBeCaughtBy(type)) {
         this.message(e.species.requiredWeapon() == WeaponType.NET_GUN ? "Dangerous! Use the net gun" : "Use the hand net");
      } else if (!this.box.add(e.species)) {
         this.message("Box is full");
      } else {
         this.discoveryRecorder.accept(e.species);
         e.capture();
         this.message("Caught: " + e.species.displayName);
      }
   }

   private void message(String s) {
      this.notice = s;
      this.noticeTime = 2.2;
   }
   private void renderCatchMessage(GraphicsContext g, Camera c, Player p) {

      if (this.noticeTime <= 0.0) {
         return;
      }

      double x = p.x - c.x;
      double y = p.y - c.y - 100.0;

      g.save();

      g.setFont(Font.font("Arial", 20));
      g.setTextAlign(javafx.scene.text.TextAlignment.CENTER);

      g.setFill(Color.rgb(0, 0, 0, 0.7));
      g.fillRoundRect(x - 130, y - 25, 260, 40, 12, 12);

      g.setFill(Color.LIGHTGREEN);
      g.fillText(this.notice, x, y);

      g.restore();
   }

   public void renderWorld(GraphicsContext g, Camera c) {
      this.aquatic.render(g, c);
   }

   public void renderEffects(GraphicsContext g, Camera c,Player pl) {
      g.save();
      g.setStroke(Color.BEIGE);
      g.setLineWidth(3.0);

      for (NetProjectile p : this.shots) {
         double x = p.x - c.x;
         double y = p.y - c.y;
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
            int col = i / 23;
            int row = i % 23;
            g.fillText(entry.getKey().displayName + " x" + entry.getValue(), 60 + col * 250, 140 + row * 21);
            i++;
         }

         if (i == 0) {
            g.fillText("Empty", 60.0, 140.0);
         }
      }

      g.restore();
   }
}
