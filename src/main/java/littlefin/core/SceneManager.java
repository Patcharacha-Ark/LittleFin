
package littlefin.core;

import java.util.EnumMap;
import java.util.EnumSet;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import littlefin.aquatic.ActiveTime;
import littlefin.aquatic.AquaticSpecies;
import littlefin.aquatic.CatchBox;
import littlefin.audio.SoundManager;
import littlefin.entity.Boat;
import littlefin.graphics.FadeTransition;
import littlefin.scene.GameView;
import littlefin.scene.SurfaceScene;
import littlefin.scene.UnderwaterScene;
import littlefin.world.Location;

/** Coordinates game scenes, transitions, inventory, discovery and saved progress. */
public final class SceneManager {

   /** Graphics context used to draw the scene. */
   private final GraphicsContext g;
   /** Input used by this scene manager. */
   private final InputManager input;

   /** Boat used by this scene manager. */
   private final Boat boat = new Boat();
   /** Location used by this scene manager. */
   private Location location = Location.POND;
   /** Transition state used when switching scenes. */
   private final FadeTransition fade = new FadeTransition();

   /** Currently active game scene. */
   private GameView current;
   /** Home action used by this scene manager. */
   private Runnable homeAction = () -> {};

   /**
    * Registers the callback used to enter the home view.
    *
    * @param action callback invoked when the action occurs
    */
   public void setHomeAction(Runnable action) {
      this.homeAction = java.util.Objects.requireNonNull(action);
   }

   /** Flag controlling debug information. */
   private boolean debug = true;

   /** Inventory holding species captured during the dive. */
   private final CatchBox catchBox = new CatchBox(10);
   /** Boat inventory holding captured aquatic species. */
   private final CatchBox boatBox = new CatchBox(30);

   // Current world time
   /** Dive time used by this scene manager. */
   private ActiveTime diveTime = ActiveTime.DAY;

   // Aquapedia: custom appearance times
   /** Configured appearance times indexed by species. */
   private final EnumMap<AquaticSpecies, ActiveTime> speciesTimes =
           new EnumMap<>(AquaticSpecies.class);

   // Aquapedia: discovered species
   /** Species discovered by the player. */
   private final EnumSet<AquaticSpecies> discoveredSpecies =
           EnumSet.noneOf(AquaticSpecies.class);

   /**
    * Creates a scene manager with the supplied configuration.
    *
    * @param g graphics context used for drawing
    * @param input input manager providing keyboard and mouse state
    */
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
   /** Initializes the species appearance and discovery data. */
   private void initializeAquapedia() {

      for (AquaticSpecies species : AquaticSpecies.values()) {
         speciesTimes.put(species, species.activeTime);
      }
   }

   /**
    * Returns the current debug.
    *
    * @return true if the check succeeds; false otherwise
    */
   public boolean debug() {
      return this.debug;
   }

   // Switch to underwater scene
   /** Transitions from the surface to the underwater scene. */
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
   /** Returns to the surface scene. */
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
   /**
    * Changes the current destination and its associated scene.
    *
    * @param destination destination used by the operation
    */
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
   /**
    * Returns the configured appearance time for a species.
    *
    * @param species aquatic species involved in the operation
    * @return the appearance time result
    */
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
   /**
    * Returns the configured appearance time for a species.
    *
    * @param species aquatic species involved in the operation
    * @return the species time result
    */
   public ActiveTime getSpeciesTime(AquaticSpecies species) {
      return appearanceTime(species);
   }

   // Change appearance time of a species
   /**
    * Changes the configured appearance time for a species.
    *
    * @param species aquatic species involved in the operation
    * @param time time value used by this operation
    */
   public void setAppearanceTime(
           AquaticSpecies species,
           ActiveTime time) {

      if (species != null && time != null) {
         speciesTimes.put(species, time);
      }
   }

   // Get current world time
   /**
    * Returns the current time-of-day setting.
    *
    * @return the active time result
    */
   public ActiveTime activeTime() {
      return this.diveTime;
   }

   // Change world time
   /**
    * Updates the time-of-day setting.
    *
    * @param time time value used by this operation
    */
   public void setActiveTime(ActiveTime time) {

      if (time == ActiveTime.DAY || time == ActiveTime.NIGHT) {
         this.diveTime = time;
      }
   }

   // Record a newly discovered species
   /**
    * Records a species as discovered by the player.
    *
    * @param species aquatic species involved in the operation
    */
   public void recordDiscovery(AquaticSpecies species) {

      if (species != null) {
         discoveredSpecies.add(species);
      }
   }

   // Check whether a species has been discovered
   /**
    * Checks whether the specified species has been discovered.
    *
    * @param species aquatic species involved in the operation
    * @return true if the check succeeds; false otherwise
    */
   public boolean discovered(AquaticSpecies species) {

      return species != null
              && discoveredSpecies.contains(species);
   }

   // Get number of discovered species
   /**
    * Counts the species discovered by the player.
    *
    * @return the discovered count result
    */
   public int discoveredCount() {
      return discoveredSpecies.size();
   }
   /** Starts surface ambience. */
   private void startSurfaceAmbience() {

      // Stop previous surface ambience first.
      SoundManager.stop("pond");
      SoundManager.stop("river");
      SoundManager.stop("sea");

      String place = this.location.name().toUpperCase();

      switch (place) {
         case "POND" ->
                 SoundManager.loop("pond");

         case "RIVER" ->
                 SoundManager.loop("river");

         case "SEA" ->
                 SoundManager.loop("sea");

         default -> {
            // No surface ambience for other locations.
         }
      }
   }

   /** Stops surface ambience. */
   private void stopSurfaceAmbience() {
      SoundManager.stop("pond");
      SoundManager.stop("river");
      SoundManager.stop("sea");
   }
   // Update game
   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param dt elapsed time in seconds
    */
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
   /** Draws the current state to the supplied graphics context. */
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
   /**
    * Returns the current catch box.
    *
    * @return the catch box result
    */
   public CatchBox catchBox() {
      return this.catchBox;
   }

   // Boat storage
   /**
    * Returns the current boat box.
    *
    * @return the boat box result
    */
   public CatchBox boatBox() {
      return this.boatBox;
   }

   // Transfer one species to boat storage
   /**
    * Transfers one captured specimen to the boat box, restoring it if the destination is full.
    *
    * @param species aquatic species involved in the operation
    * @return true if the transfer succeeds; false otherwise
    */
   public boolean transferOne(AquaticSpecies species) {
      if (!this.catchBox.remove(species)) {
         return false;
      }

      if (!this.boatBox.add(species)) {
         this.catchBox.add(species);
         return false;
      }

      return true;
   }

   // Release one species
   /**
    * Removes one specimen from the diving inventory.
    *
    * @param species aquatic species involved in the operation
    * @return true if a specimen was removed; false otherwise
    */
   public boolean releaseOne(AquaticSpecies species) {
      return this.catchBox.remove(species);
   }
   // Persistent progress; Continue resumes safely at the surface.
   /**
    * Stores or collects the current game progress.
    *
    * @return the save progress result
    */
   public java.util.Properties saveProgress() {
      var p = new java.util.Properties();
      p.setProperty("location", location.name());
      p.setProperty("boat.x", Double.toString(boat.x));
      p.setProperty("boat.facing", Integer.toString(boat.facing));
      p.setProperty("time", diveTime.name());
      for (var species : AquaticSpecies.values()) {
         String key = species.name();
         p.setProperty("caught." + key, Integer.toString(catchBox.count(species)));
         p.setProperty("stored." + key, Integer.toString(boatBox.count(species)));
         p.setProperty("seen." + key, Boolean.toString(discovered(species)));
         p.setProperty("appearance." + key, appearanceTime(species).name());
      }
      return p;
   }

   /**
    * Restores game state from the saved properties.
    *
    * @param p properties containing saved game progress
    */
   public void loadProgress(java.util.Properties p) {
      catchBox.clear();
      boatBox.clear();
      Location dest = Location.valueOf(p.getProperty("location", "POND"));
      if (dest == Location.HOME) dest = Location.POND;
      double x = Double.parseDouble(p.getProperty("boat.x", "640"));
      if (!Double.isFinite(x)) throw new IllegalArgumentException("Invalid boat position");
      int facing = Integer.parseInt(p.getProperty("boat.facing", "1"));
      ActiveTime time = ActiveTime.valueOf(p.getProperty("time", "DAY"));
      for (var species : AquaticSpecies.values()) {
         String key = species.name();
         int caught = Integer.parseInt(p.getProperty("caught." + key, "0"));
         int stored = Integer.parseInt(p.getProperty("stored." + key, "0"));
         if (caught < 0 || stored < 0 || caught > catchBox.capacity() || stored > boatBox.capacity())
            throw new IllegalArgumentException("Invalid inventory");
         for (int i = 0; i < caught; i++) if (!catchBox.add(species)) throw new IllegalArgumentException("Catch box overflow");
         for (int i = 0; i < stored; i++) if (!boatBox.add(species)) throw new IllegalArgumentException("Boat box overflow");
         if (Boolean.parseBoolean(p.getProperty("seen." + key, "false"))) recordDiscovery(species);
         setAppearanceTime(species, ActiveTime.valueOf(p.getProperty("appearance." + key, species.activeTime.name())));
      }
      location = dest;
      boat.x = Math.max(120, Math.min(3720, x));
      boat.facing = facing < 0 ? -1 : 1;
      setActiveTime(time);
      current = new SurfaceScene(this, input, boat, location);
      input.clear();
   }
}
