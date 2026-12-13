package littlefin.aquatic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import littlefin.config.GameConfig;
import littlefin.entity.Player;
import littlefin.graphics.Camera;
import littlefin.world.Location;

public final class AquaticManager {
   private final List<AquaticEntity> entities = new ArrayList<>();

   public AquaticManager(
           Location location,
           ActiveTime time,
           boolean allTimes,
           double spawnX,
           java.util.function.Function<AquaticSpecies, ActiveTime> timeProvider) {

      Random rng = new Random();

      for (AquaticSpecies s : AquaticSpecies.values()) {
         ActiveTime speciesTime = timeProvider.apply(s);

         if (s.habitat == location &&
                 (allTimes || speciesTime.matches(time))) {

            double r = s.size / 2.0;
            double lo = Math.max(r, 2130.0 * s.minDepth);
            double hi = Math.min(2130.0 - r, 2130.0 * s.maxDepth);

            double center = s.movement == Movement.SCHOOLING
                    ? GameConfig.clamp(
                    spawnX + (rng.nextDouble() - 0.5) * 1000.0,
                    r, 3840.0 - r)
                    : 0.0;

            double groupY = lo + rng.nextDouble() * Math.max(0.0, hi - lo);
            double phase = rng.nextDouble() * Math.PI * 2.0;

            for (int i = 0; i < s.population; i++) {
               double x = s.movement == Movement.SCHOOLING
                       ? GameConfig.clamp(
                       center + (i - s.population / 2.0) * 55.0,
                       r, 3840.0 - r)
                       : r + rng.nextDouble() * (3840.0 - 2.0 * r);

               if (i == 0 && s.temperament != Temperament.AGGRESSIVE && lo < 500.0) {
                  x = GameConfig.clamp(
                          spawnX + 180.0 + rng.nextDouble() * 240.0,
                          r, 3840.0 - r);
               }

               double y = s.movement == Movement.SCHOOLING
                       ? GameConfig.clamp(
                       groupY + (rng.nextDouble() - 0.5) * 75.0,
                       lo, hi)
                       : lo + rng.nextDouble() * Math.max(0.0, hi - lo);

               if (i == 0 && s.temperament != Temperament.AGGRESSIVE && lo < 500.0) {
                  y = GameConfig.clamp(220.0 + rng.nextDouble() * 180.0, lo, hi);
               }

               this.entities.add(
                       s.creature
                               ? new Creature(s, x, y, phase + i * 0.08)
                               : new Fish(s, x, y, phase + i * 0.08));
            }
         }
      }
   }

   public List<AquaticEntity> entities() {
      return Collections.unmodifiableList(this.entities);
   }

   public void update(double dt, Player player, DiveOxygen health) {
      for (AquaticEntity e : this.entities) {
         e.update(dt, player, health);
      }

      this.entities.removeIf(AquaticEntity::isCaught);
   }

   public void render(GraphicsContext g, Camera c) {
      for (AquaticEntity e : this.entities) {
         e.render(g, c);
      }
   }
}
