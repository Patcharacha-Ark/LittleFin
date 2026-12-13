
package littlefin.scene;

import littlefin.config.GameConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import littlefin.aquatic.AquaticSpecies;
import littlefin.aquatic.CatchBox;
import littlefin.audio.SoundManager;
import littlefin.core.InputManager;
import littlefin.core.SceneManager;
import littlefin.entity.Boat;
import littlefin.graphics.Assets;
import littlefin.graphics.Camera;
import littlefin.graphics.ParallaxBackground;
import littlefin.graphics.Hud;
import littlefin.graphics.AquapediaUI;
import littlefin.world.Location;

/** Controls the surface scene, boat navigation, storage and location selection. */
public final class SurfaceScene implements GameView {

   /** Manager used by this surface scene. */
   private final SceneManager manager;
   /** Input used by this surface scene. */
   private final InputManager input;
   /** Boat used by this surface scene. */
   private final Boat boat;

   /** Camera used by this surface scene. */
   private final Camera camera = new Camera(GameConfig.WORLD_WIDTH, GameConfig.SURFACE_HEIGHT);
   /** Background used by this surface scene. */
   private final ParallaxBackground background;
   /** Location used by this surface scene. */
   private final Location location;
   /** Location previews used by this surface scene. */
   private final ParallaxBackground[] locationPreviews =
           new ParallaxBackground[Location.values().length];

   /** Jump used by this surface scene. */
   private double jump = -1.0;
   /** Time used by this surface scene. */
   private double time;

   // Storage
   /** Whether show storage is active or enabled. */
   private boolean showStorage;
   /** Selected index used by this surface scene. */
   private int selectedIndex;
   /** Storage message used by this surface scene. */
   private String storageMessage = "";

   // Location map
   /** Whether show location map is active or enabled. */
   private boolean showLocationMap;
   /** Whether map triggered is active or enabled. */
   private boolean mapTriggered;
   /** Selected location used by this surface scene. */
   private int selectedLocation;

   /** Locations used by this surface scene. */
   private final Location[] locations = Location.values();
   /** Aquapedia used by this surface scene. */
   private AquapediaUI aquapedia;

   /**
    * Creates a surface scene with the supplied configuration.
    *
    * @param manager manager used by the operation
    * @param input input manager providing keyboard and mouse state
    * @param boat boat used by the operation
    * @param location destination or habitat to use
    */
   public SurfaceScene(
           SceneManager manager,
           InputManager input,
           Boat boat,
           Location location) {

      this.manager = manager;
      this.input = input;
      this.boat = boat;
      this.location = location;
      this.aquapedia = new AquapediaUI(manager, input);

      this.background = new ParallaxBackground(location, false);

      for (int i = 0; i < this.locations.length; i++) {
         this.locationPreviews[i] =
                 new ParallaxBackground(this.locations[i], false);
      }

      this.camera.snap(boat.x, 400.0);

      this.selectedLocation = location.ordinal();

// Start ambience for current surface location.
      startSurfaceAmbience();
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

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param dt elapsed time in seconds
    */
   @Override
   public void update(double dt) {
   
      this.time += dt;

      // LOCATION MAP CONTROLS
      if (this.showLocationMap) {
         this.updateLocationMap();
         return;
      }

      // STORAGE CONTROLS
      if (this.jump < 0.0 && this.input.tap(KeyCode.E)) {

         this.showStorage = !this.showStorage;
         this.selectedIndex = 0;
         this.storageMessage = "";
         if (this.showStorage) {
            SoundManager.play("openBox");
         }
      }

      if (this.showStorage) {
         this.updateStorage();
         return;
      }

      if (this.jump >= 0.0) {

         this.jump += dt;

         if (this.jump >= 0.65) {

            stopSurfaceAmbience();
            this.boat.stopPaddlingSound();

            this.manager.dive();
            return;
         }

      } else {

         this.boat.update(this.input.horizontal(), dt);

         if (this.input.tap(KeyCode.SPACE)) {
            this.jump = 0.0;
         }
      }

      // Open map at leftmost boat position
      if (this.boat.x <= 120.0 && !this.mapTriggered) {
         this.boat.stopPaddlingSound();

         this.showLocationMap = true;
         this.mapTriggered = true;
         this.selectedLocation = this.location.ordinal();

         return;
      }

      // Allow map to open again after leaving the left edge
      if (this.boat.x > 200.0) {
         this.mapTriggered = false;
      }

      this.camera.follow(this.boat.x, 400.0, dt);
      this.aquapedia.update(true);
   }

   // LOCATION MAP


   /** Updates the location map state. */
   private void updateLocationMap() {

      // Mouse selection
      if (this.input.mouseClicked()) {

         double mx = this.input.mouseX();
         double my = this.input.mouseY();

         this.input.clearMouseClick();

         for (int i = 0; i < this.locations.length; i++) {

            double x = 730;
            double y = 215 + i * 82;

            if (mx >= x && mx <= x + 420
                    && my >= y && my <= y + 68) {

               this.selectedLocation = i;
               this.manager.travelTo(this.locations[i]);
               this.showLocationMap = false;
               return;
            }
         }
      }

      // Previous destination
      if (this.input.tap(KeyCode.UP)
              || this.input.tap(KeyCode.W)) {

         this.selectedLocation--;

         if (this.selectedLocation < 0) {
            this.selectedLocation = this.locations.length - 1;
         }
      }

// Next destination
      if (this.input.tap(KeyCode.DOWN)
              || this.input.tap(KeyCode.S)) {

         this.selectedLocation++;

         if (this.selectedLocation >= this.locations.length) {
            this.selectedLocation = 0;
         }
      }
      // Travel to selected destination
      if (this.input.tap(KeyCode.ENTER)) {

         Location destination =
                 this.locations[this.selectedLocation];

         this.manager.travelTo(destination);
         this.showLocationMap = false;
         return;
      }

      // Close map
      if (this.input.tap(KeyCode.ESCAPE)) {
         this.showLocationMap = false;
      }
   }



   // STORAGE SYSTEM
   /** Updates the storage state. */
   private void updateStorage() {

      List<AquaticSpecies> species = this.divingSpecies();

      if (species.isEmpty()) {
         this.selectedIndex = 0;
      } else {
         this.selectedIndex = Math.max(
                 0,
                 Math.min(this.selectedIndex, species.size() - 1)
         );
      }

      if (this.input.tap(KeyCode.UP)) {
         this.selectedIndex =
                 Math.max(0, this.selectedIndex - 1);
      }

      if (this.input.tap(KeyCode.DOWN)) {
         this.selectedIndex = Math.min(
                 Math.max(0, species.size() - 1),
                 this.selectedIndex + 1
         );
      }

      if (species.isEmpty()) {

         if (this.input.tap(KeyCode.T)) {
            this.storageMessage = "Diving Box is empty";
         }

         if (this.input.tap(KeyCode.R)) {
            this.storageMessage = "No fish to release";
         }

         return;
      }

      AquaticSpecies selected = species.get(this.selectedIndex);

      if (this.input.tap(KeyCode.T)) {

         if (this.manager.transferOne(selected)) {
            this.storageMessage =
                    "Transferred: " + selected.displayName;
         } else {
            this.storageMessage = "Boat Box is full!";
         }
      }

      if (this.input.tap(KeyCode.R)) {

         if (this.manager.releaseOne(selected)) {

            this.storageMessage =
                    "Released " + selected.displayName
                            + " into the water";

            this.selectedIndex = 0;
         }
      }
   }

   /**
    * Returns the current diving species.
    *
    * @return the diving species result
    */
   private List<AquaticSpecies> divingSpecies() {

      List<AquaticSpecies> result = new ArrayList<>();

      for (Map.Entry<AquaticSpecies, Integer> entry
              : this.manager.catchBox().items().entrySet()) {

         if (entry.getValue() > 0) {
            result.add(entry.getKey());
         }
      }

      return result;
   }

   /**
    * Draws the current state to the supplied graphics context.
    *
    * @param g graphics context used for drawing
    */
   @Override
   public void render(GraphicsContext g) {

      this.background.draw(
              g,
              this.camera,
              this.manager.activeTime()
      );

      double x = this.boat.x - this.camera.x;
      double y = 660.0 + Math.sin(this.time * 2.5) * 3.0;

      Image image = Assets.image("sprites/boat/boat.png");

      if (image != null) {

         g.drawImage(image, x - 80.0, y - 64.0, 160.0, 80.0);

      } else {

         g.setFill(Color.web("#855d40"));

         g.fillPolygon(
                 new double[]{x - 80.0, x + 80.0,
                         x + 55.0, x - 54.0},
                 new double[]{y - 16.0, y - 16.0,
                         y + 18.0, y + 18.0},
                 4
         );

         g.setFill(Color.web("#d4ad77"));
         g.fillRect(x - 77.0, y - 20.0, 154.0, 9.0);
      }

      double p = this.jump < 0.0
              ? 0.0
              : Math.min(1.0, this.jump / 0.65);

      double px = x + (
              this.jump < 0.0 ? 0.0 : this.boat.facing * 100 * p
      );

      double py = y - 28.0 + (
              this.jump < 0.0
                      ? 0.0
                      : -85.0 * Math.sin(Math.PI * p) + 35.0 * p
      );

      Image person = Assets.image("sprites/player/standing.png");

      if (person != null) {

         g.drawImage(person, px - 32.0, py - 64.0, 64.0, 64.0);

      } else {

         g.setFill(Color.web("#e8b66d"));
         g.fillRect(px - 13.0, py - 38.0, 26.0, 29.0);

         g.setFill(Color.web("#f1d3a7"));
         g.fillRect(px - 12.0, py - 55.0, 24.0, 19.0);

         g.setFill(Color.web("#3f555d"));
         g.fillRect(px - 11.0, py - 10.0, 8.0, 12.0);
         g.fillRect(px + 3.0, py - 10.0, 8.0, 12.0);
      }

      this.background.drawForeground(g, this.camera, this.manager.activeTime());

      Hud.draw(
              g,
              this.location + " / SURFACE",
              "A D or arrows: boat | SPACE: dive | E: storage",
              "",
              false
      );

      if (this.showStorage) {
         this.drawStorage(g);
      }

      if (this.showLocationMap) {
         this.drawLocationMap(g);
      }
      this.aquapedia.renderSurfaceTimeSelector(g);
      this.aquapedia.render(g);
   }


   /**
    * Draws the location map using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    */
   private void drawLocationMap(GraphicsContext g) {

      g.save();

      // Soft dark overlay
      g.setFill(Color.rgb(12, 25, 27, 0.65));
      g.fillRect(0, 0, 1280, 800);

      // Main map window
      g.setFill(Color.web("#E8DFC5"));
      g.fillRoundRect(55, 75, 1170, 650, 24, 24);

      g.setStroke(Color.web("#8C7958"));
      g.setLineWidth(3);
      g.strokeRoundRect(55, 75, 1170, 650, 24, 24);

      // Header
      g.setFill(Color.web("#405B4B"));
      g.setFont(Font.font("Arial", 30));
      g.fillText("EXPLORE NEW WATERS", 100, 135);

      g.setFill(Color.web("#897B60"));
      g.setFont(Font.font("Arial", 14));
      g.fillText("Choose your next fishing destination", 102, 163);

      // Selected location preview
      double previewX = 100;
      double previewY = 205;
      double previewWidth = 590;
      double previewHeight = 330;

      // Preview shadow
      g.setFill(Color.web("#B9AC91"));
      g.fillRoundRect(
              previewX + 5, previewY + 6,
              previewWidth, previewHeight,
              16, 16
      );

      // Preview background
      g.setFill(Color.web("#B5C8B4"));
      g.fillRoundRect(
              previewX, previewY,
              previewWidth, previewHeight,
              16, 16
      );

      // Draw actual Surface Scene background
      this.locationPreviews[this.selectedLocation].drawPreview(
              g,
              previewX + 5,
              previewY + 5,
              previewWidth - 10,
              previewHeight - 10,
              this.manager.activeTime()
      );

      // Preview border
      g.setStroke(Color.web("#8C7958"));
      g.setLineWidth(2);
      g.strokeRoundRect(
              previewX, previewY,
              previewWidth, previewHeight,
              16, 16
      );

      // Selected destination name strip
      g.setFill(Color.rgb(35, 49, 39, 0.82));
      g.fillRoundRect(
              previewX + 15, previewY + 260,
              260, 55,
              10, 10
      );

      g.setFill(Color.web("#FFF1D4"));
      g.setFont(Font.font("Arial", 24));
      g.fillText(
              locations[selectedLocation].name(),
              previewX + 30,
              previewY + 294
      );

      // Destination list
      g.setFill(Color.web("#405B4B"));
      g.setFont(Font.font("Arial", 19));
      g.fillText("DESTINATIONS", 745, 190);

      String[] descriptions = {
              "A quiet place surrounded by nature.",
              "Follow the flowing water and explore.",
              "Discover creatures beneath the blue sea.",
              "Return to your cozy home and aquarium."
      };

      for (int i = 0; i < locations.length; i++) {

         double x = 730;
         double y = 215 + i * 82;

         boolean selected = i == selectedLocation;
         boolean current = locations[i] == location;

         // Row background
         g.setFill(selected
                 ? Color.web("#A9B995")
                 : Color.web("#D8CFB6"));

         g.fillRoundRect(x, y, 420, 68, 12, 12);

         // Selected border
         g.setStroke(selected
                 ? Color.web("#526D4E")
                 : Color.web("#B7A98B"));

         g.setLineWidth(selected ? 3 : 1);
         g.strokeRoundRect(x, y, 420, 68, 12, 12);

         // Location name
         g.setFill(Color.web("#354B3D"));
         g.setFont(Font.font("Arial", 18));

         g.fillText(
                 locations[i].name(),
                 x + 20,
                 y + 29
         );

         // Current location
         if (current) {
            g.setFill(Color.web("#8A6740"));
            g.setFont(Font.font("Arial", 10));
            g.fillText("YOUR LOCATION", x + 285, y + 25);
         }

         // Selected indicator
         if (selected) {
            g.setFill(Color.web("#526D4E"));
            g.setFont(Font.font("Arial", 11));
            g.fillText("SELECTED", x + 20, y + 51);
         } else {
            g.setFill(Color.web("#887D66"));
            g.setFont(Font.font("Arial", 11));
            g.fillText("PRESS TO EXPLORE", x + 20, y + 51);
         }
      }

      // Description
      g.setFill(Color.web("#405B4B"));
      g.setFont(Font.font("Arial", 16));
      g.fillText(
              descriptions[selectedLocation],
              105,
              575
      );

      // Footer
      g.setFill(Color.web("#75684F"));
      g.setFont(Font.font("Arial", 13));

      g.fillText(
              "W / S  or  UP / DOWN     CHANGE DESTINATION",
              105, 655
      );

      g.fillText(
              "ENTER / CLICK     TRAVEL",
              730, 655
      );

      g.fillText(
              "ESC     CLOSE MAP",
              730, 685
      );

      g.restore();
   }






   // DRAW STORAGE
   /**
    * Draws the storage using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    */
   private void drawStorage(GraphicsContext g) {

      CatchBox divingBox = this.manager.catchBox();
      CatchBox boatBox = this.manager.boatBox();

      g.save();

      g.setFill(Color.rgb(8, 25, 35, 0.96));
      g.fillRoundRect(260, 95, 760, 600, 18, 18);

      g.setFont(Font.font("Arial", 25));
      g.setFill(Color.WHITE);
      g.fillText("BOAT STORAGE", 290, 135);

      g.setFont(Font.font("Arial", 16));

      g.fillText(
              "DIVING BOX  " + divingBox.size()
                      + " / " + divingBox.capacity(),
              300, 185
      );

      g.fillText(
              "BOAT BOX  " + boatBox.size()
                      + " / " + boatBox.capacity(),
              680, 185
      );

      g.setStroke(Color.rgb(255, 255, 255, 0.35));
      g.strokeLine(640, 165, 640, 555);

      List<AquaticSpecies> species = this.divingSpecies();

      g.setFont(Font.font("Arial", 16));

      if (species.isEmpty()) {
         g.fillText("Empty", 310, 225);
      }

      for (int i = 0; i < species.size(); i++) {

         AquaticSpecies fish = species.get(i);
         int amount = divingBox.count(fish);
         double rowY = 225 + i * 29.0;

         if (i == this.selectedIndex) {
            g.setFill(Color.rgb(210, 180, 100, 0.35));
            g.fillRoundRect(290, rowY - 19, 320, 27, 7, 7);
         }

         g.setFill(Color.WHITE);

         g.fillText(
                 (i == this.selectedIndex ? "> " : "  ")
                         + fish.displayName + " x" + amount,
                 305, rowY
         );
      }

      int i = 0;

      for (Map.Entry<AquaticSpecies, Integer> entry
              : boatBox.items().entrySet()) {

         double rowY = 225 + i * 29.0;

         g.setFill(Color.WHITE);

         g.fillText(
                 entry.getKey().displayName + " x" + entry.getValue(),
                 680, rowY
         );

         i++;
      }

      if (i == 0) {
         g.fillText("Empty", 680, 225);
      }

      g.setFill(Color.LIGHTGREEN);
      g.fillText("UP / DOWN: Select fish", 300, 590);
      g.fillText("T: Transfer one fish", 300, 620);

      g.setFill(Color.SALMON);
      g.fillText("R: Release selected fish into water", 600, 590);

      g.setFill(Color.WHITE);
      g.fillText("E: Close storage", 600, 620);

      if (!this.storageMessage.isEmpty()) {
         g.setFill(Color.YELLOW);
         g.fillText(this.storageMessage, 300, 665);
      }

      g.restore();
   }
}
