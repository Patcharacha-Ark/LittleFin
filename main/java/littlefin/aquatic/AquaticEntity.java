package littlefin.aquatic;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import littlefin.config.GameConfig;
import littlefin.entity.Player;
import littlefin.graphics.Assets;
import littlefin.graphics.Camera;

public abstract class AquaticEntity implements Catchable, Tankable {
   public final AquaticSpecies species;
   protected double x;
   protected double y;
   protected double homeY;
   protected double age;
   protected double vx;
   protected double vy;
   protected boolean right;
   private boolean caught;
   private final Image sprite;
   protected final double phase;

   protected AquaticEntity(AquaticSpecies species, double x, double y, double phase) {
      this.species = species;
      this.x = x;
      this.y = y;
      this.homeY = y;
      this.phase = phase;
      this.right = Math.cos(phase) >= 0.0;
      this.sprite = Assets.image(species.spritePath());
   }

   public double x() {
      return this.x;
   }

   public double y() {
      return this.y;
   }

   public double radius() {
      return this.species.size * 0.35;
   }

   public double distance(double px, double py) {
      return Math.hypot(px - this.x, py - this.y);
   }

   @Override
   public boolean isCaught() {
      return this.caught;
   }

   @Override
   public void capture() {
      this.caught = true;
   }

   @Override
   public boolean canBeCaughtBy(WeaponType w) {
      return !this.caught && this.species.requiredWeapon() == w;
   }

   @Override
   public int getTankSpace() {
      return this.species.size >= 140.0 ? 3 : (this.species.size >= 95.0 ? 2 : 1);
   }

   public abstract void update(double var1, Player var3, DiveOxygen var4);

   protected void move(double dt, Player p, DiveOxygen health, boolean bottom) {
      if (!this.caught) {
         this.age += dt;
         double speed = this.species.speed;
         double dx = p.x - this.x;
         double dy = p.y - this.y;
         double dist = Math.hypot(dx, dy);
         double tx = this.right ? speed : -speed;
         double ty = 0.0;
         switch (this.species.movement) {
            case NORMAL:
               ty = Math.sin(this.age * 1.7 + this.phase) * speed * 0.22;
               break;
            case SCHOOLING:
               tx = (this.right ? 1 : -1) * speed * (0.8 + 0.2 * Math.sin(this.age + this.phase));
               ty = Math.sin(this.age * 1.2 + this.phase) * speed * 0.16;
               break;
            case ERRATIC:
               tx = (this.right ? 1 : -1) * speed * (0.65 + 0.35 * Math.sin(this.age * 3.0 + this.phase));
               ty = Math.sin(this.age * 4.0 + this.phase) * speed * 0.48;
               break;
            case SLOW_GLIDE:
               ty = Math.sin(this.age * 0.75 + this.phase) * speed * 0.1;
               break;
            case HOVER:
               tx *= 0.4;
               ty = Math.sin(this.age * 2.0 + this.phase) * speed * 0.4;
               break;
            case BOTTOM_DWELLING:
               ty = 0.0;
               break;
            case STATIONARY:
               tx = 0.0;
         }

         if (!bottom) {
            ty += GameConfig.clamp((this.homeY - this.y) * 0.45, -speed * 0.35, speed * 0.35);
         }

         if (this.species.temperament == Temperament.SKITTISH && dist < 175.0 && dist > 0.0) {
            tx = -dx / dist * speed * 1.5;
            ty = -dy / dist * speed * 1.1;
         }

         if (this.species.temperament == Temperament.AGGRESSIVE && dist < 240.0 && dist > 0.0 && speed > 0.0) {
            tx = dx / dist * speed * 1.35;
            ty = dy / dist * speed * 1.35;
         }

         if (bottom) {
            ty = 0.0;
         }

         double smooth = 1.0 - Math.exp(-7.0 * dt);
         this.vx = this.vx + (tx - this.vx) * smooth;
         this.vy = this.vy + (ty - this.vy) * smooth;
         double r = this.species.size / 2.0;
         this.x = this.x + this.vx * dt;
         this.y = this.y + this.vy * dt;
         if (this.x < r) {
            this.x = r;
            this.right = true;
            this.vx = Math.abs(this.vx);
         } else if (this.x > 3840.0 - r) {
            this.x = 3840.0 - r;
            this.right = false;
            this.vx = -Math.abs(this.vx);
         } else if (Math.abs(this.vx) > 2.0) {
            this.right = this.vx > 0.0;
         }

         double lo = Math.max(r, 2130.0 * this.species.minDepth);
         double hi = Math.min(2130.0 - r, 2130.0 * this.species.maxDepth);
         this.y = GameConfig.clamp(this.y, Math.min(lo, hi), hi);
         if (this.species.temperament == Temperament.AGGRESSIVE && this.distance(p.x, p.y) < this.radius() + 42.0) {
            health.hit(this.species.damage);
         }
      }
   }

   public void render(GraphicsContext g, Camera c) {
      if (!this.caught) {
         double sx = this.x - c.x;
         double sy = this.y - c.y;
         double s = this.species.size;
         if (!(sx < -s) && !(sx > 1280.0 + s) && !(sy < -s) && !(sy > 800.0 + s)) {
            g.save();
            g.translate(sx, sy);
            if (!this.right) {
               g.scale(-1.0, 1.0);
            }

            g.setImageSmoothing(false);
            if (this.sprite != null && !this.sprite.isError() && this.sprite.getWidth() > 0.0 && this.sprite.getHeight() > 0.0) {
               double scale = s / Math.max(this.sprite.getWidth(), this.sprite.getHeight());
               double w = this.sprite.getWidth() * scale;
               double h = this.sprite.getHeight() * scale;
               g.drawImage(this.sprite, -w / 2.0, -h / 2.0, w, h);
            } else {
               g.setFill(Color.hsb((this.species.ordinal() * 47 + 25) % 360, 0.55, 0.9));
               g.fillOval(-s * 0.38, -s * 0.23, s * 0.76, s * 0.46);
               if (!this.species.creature) {
                  g.fillPolygon(new double[]{-s * 0.25, -s * 0.5, -s * 0.5}, new double[]{0.0, -s * 0.24, s * 0.24}, 3);
               } else {
                  for (int i = 0; i < 3; i++) {
                     g.strokeLine(-s * 0.28 + i * s * 0.23, s * 0.12, -s * 0.35 + i * s * 0.23, s * 0.38);
                  }
               }

               g.setFill(Color.BLACK);
               g.fillOval(s * 0.19, -s * 0.08, s * 0.07, s * 0.07);
            }

            g.restore();
            if (this.species.temperament == Temperament.AGGRESSIVE) {
               g.setFill(Color.SALMON);
               g.fillText("!", sx - 3.0, sy - s * 0.45 - 5.0);
            }
         }
      }
   }
   }

