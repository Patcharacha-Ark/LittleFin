package littlefin.aquatic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

import javafx.scene.canvas.GraphicsContext;

import littlefin.config.GameConfig;
import littlefin.entity.Player;
import littlefin.graphics.Camera;
import littlefin.world.Location;

/** Spawns, updates and renders the aquatic entities of a dive. */
public final class AquaticManager {

   /** Horizontal extent of the game world in pixels. */
   private static final double WORLD_WIDTH = GameConfig.WORLD_WIDTH;
   /** World-space vertical coordinate of the seabed. */
   private static final double SEABED_Y = GameConfig.LAKEBED;

   /** Aquatic entities spawned for the current dive. */
   private final List<AquaticEntity> entities = new ArrayList<>();

   /**
    * Creates an aquatic manager with the supplied configuration.
    *
    * @param location destination or habitat to use
    * @param time time value used by this operation
    * @param allTimes whether to ignore time-of-day filtering
    * @param spawnX horizontal reference position for spawning
    * @param timeProvider function returning the appearance time for a species
    */
   public AquaticManager(
           Location location,
           ActiveTime time,
           boolean allTimes,
           double spawnX,
           Function<AquaticSpecies, ActiveTime> timeProvider) {

      Random random = new Random();

      for (AquaticSpecies species : AquaticSpecies.values()) {

         ActiveTime speciesTime = timeProvider.apply(species);

         if (species.habitat != location
                 || (!allTimes && !speciesTime.matches(time))) {

            continue;
         }

         double halfSize = species.size / 2.0;

         boolean grounded =
                 species.movement == Movement.BOTTOM_DWELLING
                         || species.movement == Movement.STATIONARY;

         // Determine the allowed spawn depth.
         double minDepth = Math.max(
                 halfSize,
                 SEABED_Y * species.minDepth
         );

         double maxDepth = grounded
                 ? SEABED_Y - halfSize
                 : Math.min(
                 SEABED_Y - halfSize,
                 SEABED_Y * species.maxDepth
         );

         minDepth = Math.min(minDepth, maxDepth);

         // Determine the center of a school of fish.
         double groupCenterX =
                 species.movement == Movement.SCHOOLING
                         ? GameConfig.clamp(
                         spawnX
                                 + (random.nextDouble() - 0.5)
                                 * 1000.0,
                         halfSize,
                         WORLD_WIDTH - halfSize
                 )
                         : 0.0;

         double groupY;

         if (grounded) {

            // Grounded creatures always spawn on the seabed.
            groupY = maxDepth;

         } else {

            groupY = minDepth
                    + random.nextDouble()
                    * Math.max(0.0, maxDepth - minDepth);
         }

         double phase = random.nextDouble() * Math.PI * 2.0;

         for (int i = 0; i < species.population; i++) {

            double x;

            if (species.movement == Movement.SCHOOLING) {

               x = GameConfig.clamp(
                       groupCenterX
                               + (i - species.population / 2.0) * 55.0,
                       halfSize,
                       WORLD_WIDTH - halfSize
               );

            } else {

               x = halfSize
                       + random.nextDouble()
                       * (WORLD_WIDTH - 2.0 * halfSize);
            }

            // Spawn some passive swimming creatures near the player.
            boolean spawnNearPlayer =
                    !grounded
                            && i == 0
                            && species.temperament != Temperament.AGGRESSIVE
                            && minDepth < 500.0;

            if (spawnNearPlayer) {

               x = GameConfig.clamp(
                       spawnX + 180.0
                               + random.nextDouble() * 240.0,
                       halfSize,
                       WORLD_WIDTH - halfSize
               );
            }

            double y;

            if (grounded) {

               // Scallop, sea urchin, sea star, crabs, etc.
               y = SEABED_Y - halfSize;

            } else if (species.movement == Movement.SCHOOLING) {

               y = GameConfig.clamp(
                       groupY
                               + (random.nextDouble() - 0.5) * 75.0,
                       minDepth,
                       maxDepth
               );

            } else {

               y = minDepth
                       + random.nextDouble()
                       * Math.max(0.0, maxDepth - minDepth);
            }

            // Do not move grounded creatures into shallow water.
            if (spawnNearPlayer) {

               y = GameConfig.clamp(
                       220.0 + random.nextDouble() * 180.0,
                       minDepth,
                       maxDepth
               );
            }

            // Create the appropriate aquatic entity.
            AquaticEntity entity = species.creature
                    ? new Creature(
                    species,
                    x,
                    y,
                    phase + i * 0.08
            )
                    : new Fish(
                    species,
                    x,
                    y,
                    phase + i * 0.08
            );

            entities.add(entity);
         }
      }
   }

   /**
    * Returns the current aquatic entities.
    *
    * @return the list of current aquatic entities
    */
   public List<AquaticEntity> entities() {
      return Collections.unmodifiableList(entities);
   }

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param dt elapsed time in seconds
    * @param player player participating in the operation
    * @param health oxygen or health tracker affected by the operation
    */
   public void update(
           double dt,
           Player player,
           DiveOxygen health) {

      for (AquaticEntity entity : entities) {
         entity.update(dt, player, health);
      }

      entities.removeIf(AquaticEntity::isCaught);
   }

   /**
    * Draws the current state to the supplied graphics context.
    *
    * @param g graphics context used for drawing
    * @param camera camera supplying the viewport offset
    */
   public void render(
           GraphicsContext g,
           Camera camera) {

      for (AquaticEntity entity : entities) {
         entity.render(g, camera);
      }
   }
}