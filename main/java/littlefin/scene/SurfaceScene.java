
package littlefin.scene;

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
import littlefin.core.InputManager;
import littlefin.core.SceneManager;
import littlefin.entity.Boat;
import littlefin.graphics.*;
import littlefin.graphics.AquapediaUI;
import littlefin.world.Location;

public final class SurfaceScene implements GameView {

   private final SceneManager manager;
   private final InputManager input;
   private final Boat boat;

   private final Camera camera = new Camera(3840.0, 800.0);
   private final ParallaxBackground background;
   private final Location location;

   private double jump = -1.0;
   private double time;

   // Storage
   private boolean showStorage;
   private int selectedIndex;
   private String storageMessage = "";

   // Location map
   private boolean showLocationMap;
   private boolean mapTriggered;
   private int selectedLocation;

   private final Location[] locations = Location.values();
   private AquapediaUI aquapedia;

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
      this.camera.snap(boat.x, 400.0);

      this.selectedLocation = location.ordinal();
   }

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

         // Play sound only when opening storage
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
            this.showLocationMap = false;
            this.manager.travelTo(this.locations[i]);
            return;
         }
      }
   }


   // STORAGE SYSTEM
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

   private List<AquaticSpecies> divingSpecies() {

      return new ArrayList<>(
              this.manager.catchBox().items().keySet()
      );
   }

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

      Hud.draw(
              g,
              this.location + " / UNDERWATER",
              this.player.getY() <= GameConfig.RETURN_DEPTH
                      ? "WASD: swim | SPACE: return to boat"
                      : "WASD: swim | Swim up to return",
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

   // DRAW LOCATION MAP
   private void drawLocationMap(GraphicsContext g) {

      g.save();

      // Dark background
      g.setFill(Color.rgb(0, 0, 0, 0.75));
      g.fillRect(0, 0, 1280, 800);

      // Main panel
      g.setFill(Color.web("#173c49"));
      g.fillRoundRect(110, 190, 1060, 410, 30, 30);

      g.setStroke(Color.web("#e5c78c"));
      g.setLineWidth(4);
      g.strokeRoundRect(110, 190, 1060, 410, 30, 30);

      // Title
      g.setFont(Font.font("Arial", 38));
      g.setFill(Color.web("#ffe3a3"));
      g.fillText("CHOOSE YOUR DESTINATION", 340, 255);

      g.setFont(Font.font("Arial", 17));
      g.setFill(Color.WHITE);
      g.fillText("Where would you like to travel?", 455, 290);

      String[] descriptions = {
              "Peaceful lake",
              "Freshwater river",
              "Deep blue ocean",
              "Your cozy home"
      };

      String[] colors = {
              "#79ad75",
              "#63b9c9",
              "#4386b5",
              "#bd9364"
      };

      double cardWidth = 225;
      double gap = 25;
      double startX = 135;

      for (int i = 0; i < locations.length; i++) {

         double cardX = startX + i * (cardWidth + gap);
         double cardY = 340;

         boolean selected = i == this.selectedLocation;

         // Card background
         g.setFill(Color.web(
                 selected ? "#f1d69c" : "#285361"
         ));

         g.fillRoundRect(
                 cardX, cardY,
                 cardWidth, 185,
                 18, 18
         );

         // Card border
         g.setStroke(Color.web(
                 selected ? "#fff3ce" : "#6b9c9e"
         ));

         g.setLineWidth(selected ? 5 : 2);

         g.strokeRoundRect(
                 cardX, cardY,
                 cardWidth, 185,
                 18, 18
         );

         // Decorative location icon
         g.setFill(Color.web(colors[i]));
         g.fillRoundRect(
                 cardX + 70,
                 cardY + 20,
                 85,
                 70,
                 15,
                 15
         );

         // Location initials
         g.setFont(Font.font("Arial", 34));
         g.setFill(Color.WHITE);

         String initial = locations[i].name().substring(0, 1);

         g.fillText(
                 initial,
                 cardX + 105,
                 cardY + 68
         );

         // Location name
         g.setFont(Font.font("Arial", 22));

         g.setFill(selected
                 ? Color.web("#173c49")
                 : Color.WHITE);

         String name = locations[i].name();

         double textWidth = name.length() * 13.0;

         g.fillText(
                 name,
                 cardX + (cardWidth - textWidth) / 2,
                 cardY + 125
         );

         // Description
         g.setFont(Font.font("Arial", 13));

         String description = descriptions[i];

         g.fillText(
                 description,
                 cardX + 35,
                 cardY + 155
         );

         if (selected) {

            g.setFont(Font.font("Arial", 15));
            g.fillText(
                    "SELECTED",
                    cardX + 78,
                    cardY + 178
            );
         }
      }

      // Instructions
      g.setFont(Font.font("Arial", 17));
      g.setFill(Color.web("#ffe3a3"));

      g.fillText(
              "W / S  or  UP / DOWN     CHANGE DESTINATION",
              355,
              555
      );

      g.fillText(
              "ENTER : TRAVEL",
              625,
              555
      );

      g.fillText(
              "ESC : CLOSE MAP",
              490,
              580
      );

      g.restore();
   }

   // DRAW STORAGE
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
