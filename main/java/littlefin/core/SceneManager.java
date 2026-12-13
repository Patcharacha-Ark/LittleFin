
package littlefin.core;

import java.util.EnumMap;
import java.util.EnumSet;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import littlefin.aquatic.ActiveTime;
import littlefin.aquatic.AquaticSpecies;
import littlefin.aquatic.CatchBox;
import littlefin.entity.Boat;
import littlefin.graphics.FadeTransition;
import littlefin.scene.GameView;
import littlefin.scene.SurfaceScene;
import littlefin.scene.UnderwaterScene;
import littlefin.world.Location;

public final class SceneManager {

   private final GraphicsContext g;
   private final InputManager input;

   private final Boat boat = new Boat();
   private Location location = Location.POND;
   private final FadeTransition fade = new FadeTransition();

   private GameView current;
   private Runnable homeAction = () -> {};

   public void setHomeAction(Runnable action) {
      this.homeAction = java.util.Objects.requireNonNull(action);
   }

   private boolean debug = true;

   private final CatchBox catchBox = new CatchBox(10);
   private final CatchBox boatBox = new CatchBox(30);

   // Current world time
   private ActiveTime diveTime = ActiveTime.DAY;

   // Aquapedia: custom appearance times
   private final EnumMap<AquaticSpecies, ActiveTime> speciesTimes =
           new EnumMap<>(AquaticSpecies.class);

   // Aquapedia: discovered species
   private final EnumSet<AquaticSpecies> discoveredSpecies =
           EnumSet.noneOf(AquaticSpecies.class);

   public SceneManager(GraphicsContext g, InputManager input) {

      this.g = g;
      this.input = input;

      initializeAquapedia();

      this.current = new SurfaceScene(
              this,
              input,
              this.boat,
              this.location
      );
   }

   // Initialize default appearance times
   private void initializeAquapedia() {

      for (AquaticSpecies species : AquaticSpecies.values()) {
         speciesTimes.put(species, species.activeTime);
      }
   }

   public boolean debug() {
      return this.debug;
   }

   // Switch to underwater scene
   public void dive() {

      this.fade.start(() -> {

         this.current = new UnderwaterScene(
                 this,
                 this.input,
                 this.boat.x,
                 this.location
         );

         this.input.clear();
      });
   }

   // Return to surface scene
   public void surface() {

      this.fade.start(() -> {

         this.current = new SurfaceScene(
                 this,
                 this.input,
                 this.boat,
                 this.location
         );

         this.input.clear();
      });
   }

   // Travel to another location
   public void travelTo(Location destination) {

      if (destination == Location.HOME) {
         input.clear();
         homeAction.run();
         return;
      }
      if (destination == null || destination == this.location) {
         return;
      }

      this.fade.start(() -> {

         this.location = destination;

         // Reset boat position
         this.boat.x = 640.0;
         this.boat.facing = 1;

         this.current = new SurfaceScene(
                 this,
                 this.input,
                 this.boat,
                 this.location
         );

         this.input.clear();
      });
   }

   // Get current appearance time of a species
   public ActiveTime appearanceTime(AquaticSpecies species) {

      if (species == null) {
         return ActiveTime.ALL_DAY;
      }

      return speciesTimes.getOrDefault(
              species,
              species.activeTime
      );
   }

   // Get species time for AquaticManager
   public ActiveTime getSpeciesTime(AquaticSpecies species) {
      return appearanceTime(species);
   }

   // Change appearance time of a species
   public void setAppearanceTime(
           AquaticSpecies species,
           ActiveTime time) {

      if (species != null && time != null) {
         speciesTimes.put(species, time);
      }
   }

   // Get current world time
   public ActiveTime activeTime() {
      return this.diveTime;
   }

   // Change world time
   public void setActiveTime(ActiveTime time) {

      if (time == ActiveTime.DAY || time == ActiveTime.NIGHT) {
         this.diveTime = time;
      }
   }

   // Record a newly discovered species
   public void recordDiscovery(AquaticSpecies species) {

      if (species != null) {
         discoveredSpecies.add(species);
      }
   }

   // Check whether a species has been discovered
   public boolean discovered(AquaticSpecies species) {

      return species != null
              && discoveredSpecies.contains(species);
   }

   // Get number of discovered species
   public int discoveredCount() {
      return discoveredSpecies.size();
   }

   // Update game
   public void update(double dt) {

      if (this.input.tap(KeyCode.F3)) {
         this.debug = !this.debug;
      }

      if (this.fade.active()) {
         this.fade.update(dt);
      } else {
         this.current.update(dt);
      }
   }

   // Render game
   public void render() {

      this.g.setImageSmoothing(false);
      this.g.setFill(Color.BLACK);
      this.g.fillRect(0.0, 0.0, 1280.0, 800.0);

      this.current.render(this.g);

      if (this.fade.active()) {
         this.g.setFill(Color.rgb(0, 0, 0, this.fade.alpha()));
         this.g.fillRect(0.0, 0.0, 1280.0, 800.0);
      }
   }

   // Diving storage
   public CatchBox catchBox() {
      return this.catchBox;
   }

   // Boat storage
   public CatchBox boatBox() {
      return this.boatBox;
   }

   // Transfer one species to boat storage
   public boolean transferOne(AquaticSpecies species) {

      if (this.catchBox.count(species) <= 0) {
         return false;
      }

      if (!this.boatBox.add(species)) {
         return false;
      }

      return this.catchBox.remove(species);
   }

   // Release one species
   public boolean releaseOne(AquaticSpecies species) {
      return this.catchBox.remove(species);
   }
}
