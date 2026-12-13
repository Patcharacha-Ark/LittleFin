
package littlefin.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

import littlefin.aquatic.ActiveTime;
import littlefin.world.Location;

/** Loads and draws environment layers with camera-dependent parallax offsets. */
public final class ParallaxBackground {

   /** Whether underwater is active or enabled. */
   private final boolean underwater;
   /** Whether river surface is active or enabled. */
   private final boolean riverSurface;
   /** Location used by this parallax background. */
   private final Location location;

   /** Home image used by this parallax background. */
   private final Image homeImage;

   /** River layers used by this parallax background. */
   private final Image[] riverLayers = new Image[7];

   /** Constant defining the river factors. */
   private static final double[] RIVER_FACTORS =
           {0, .08, .15, .35, .65, 1, 1.25};

   /** Layers used by this parallax background. */
   private final Image[] layers = new Image[5];

   /** Factors used by this parallax background. */
   private final double[] factors;
   /** Layer scales used by this parallax background. */
   private final double[] layerScales;
   /** Layer offsets x used by this parallax background. */
   private final double[] layerOffsetsX;
   /** Layer offsets y used by this parallax background. */
   private final double[] layerOffsetsY;

   /**
    * Creates a parallax background with the supplied configuration.
    *
    * @param location destination or habitat to use
    * @param underwater underwater used by the operation
    */
   public ParallaxBackground(Location location, boolean underwater) {

      this.location = location;
      this.underwater = underwater;

      this.homeImage = location == Location.HOME && !underwater
              ? Assets.image("environments/home/home.png")
              : null;

      this.riverSurface = !underwater &&
              (location == Location.RIVER ||
                      location == Location.POND ||
                      location == Location.SEA);

      if (riverSurface) {

         String[] names = {
                 "01_sky",
                 "02_clouds",
                 "03_mountains",
                 "04_pine_forest",
                 "05_riverbank",
                 "06_water",
                 "07_foreground"
         };

         if (location == Location.POND) {
            names = new String[]{
                    "01_sky", "02_clouds",
                    "03_garden_far", "04_garden_trees",
                    "05_garden_shore", "06_water",
                    "07_foreground"
            };
         }

         if (location == Location.SEA) {
            names = new String[]{
                    "01_sky", "02_clouds",
                    "03_islands", "04_coast_far",
                    "05_rocky_shore", "06_water",
                    "07_foreground"
            };
         }

         for (int i = 0; i < names.length; i++) {
            riverLayers[i] = Assets.image(
                    "environments/" + location.folder +
                            "/surface/" + names[i] + ".png"
            );
         }
      }

      String[] names = {
              "01_background",
              "02_light",
              "03_terrain_far",
              "04_vegetation",
              "05_lakebed"
      };

      this.factors = underwater
              ? new double[]{0, .1, .25, .55, 1}
              : new double[]{0, .15, .35, .65, 1};

      this.layerScales = underwater
              ? new double[]{1, 1, .5, .5, .5}
              : new double[]{1, 1, 1, 1, 1};

      this.layerOffsetsX = new double[5];
      this.layerOffsetsY = new double[5];

      for (int i = 0; i < 5; i++) {

         String path = "environments/" +
                 location.folder + "/" +
                 (underwater ? "underwater" : "surface") +
                 "/" + names[i] + ".png";

         this.layers[i] = Assets.image(path);
      }
   }

   /**
    * Draws the  using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param c camera supplying the viewport offset
    */
   public void draw(GraphicsContext g, Camera c) {
      draw(g, c, ActiveTime.DAY);
   }

   /**
    * Draws the  using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param c camera supplying the viewport offset
    * @param activeTime current time-of-day setting
    */
   public void draw(
           GraphicsContext g,
           Camera c,
           ActiveTime activeTime) {

      // HOME surface background
      if (location == Location.HOME && !underwater) {
         drawHome(g);
         return;
      }

      boolean night = activeTime == ActiveTime.NIGHT;

      if (riverSurface &&
              java.util.Arrays.stream(riverLayers)
                      .allMatch(im -> im != null && !im.isError())) {

         g.save();
         g.setImageSmoothing(false);

         for (int i = 0; i < 6; i++) {
            drawRiverLayer(g, c, i);
         }

         if (night) {
            g.setFill(Color.rgb(8, 15, 40, .45));
            g.fillRect(0, 0, 1280, 800);
         }

         g.restore();
         return;
      }

      g.save();
      g.setImageSmoothing(false);

      g.setFill(underwater
              ? getWaterColor(night)
              : night
              ? Color.web("#101b38")
              : Color.web("#B7DCE3"));

      g.fillRect(0, 0, 1280, 800);

      boolean hasLoadedImage = false;

      for (int i = 0; i < 5; i++) {

         double cameraX = c.x * factors[i];
         double cameraY = underwater ? c.y : 0;

         Image image = layers[i];

         if (image != null &&
                 !image.isError() &&
                 image.getWidth() > 0 &&
                 image.getHeight() > 0) {

            drawLayer(g, image, i, cameraX, cameraY);
            hasLoadedImage = true;

         } else {

            g.save();
            g.translate(-cameraX, -cameraY);

            if (underwater) {
               drawUnder(g, i, night);
            } else {
               drawSurface(g, i, night);
            }

            g.restore();
         }
      }

      // Underwater night lighting.
      if (underwater && night) {
         g.setFill(Color.rgb(3, 12, 38, .52));
         g.fillRect(0, 0, 1280, 800);
      }

      if (!underwater && night && hasLoadedImage) {
         g.setFill(Color.rgb(8, 15, 40, .45));
         g.fillRect(0, 0, 1280, 800);
      }

      g.restore();
   }

   /**
    * Draws the home using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    */
   private void drawHome(GraphicsContext g) {

      g.save();
      g.setImageSmoothing(false);

      if (homeImage != null &&
              !homeImage.isError() &&
              homeImage.getWidth() > 0 &&
              homeImage.getHeight() > 0) {

         g.drawImage(homeImage, 0, 0, 1280, 800);

      } else {

         g.setFill(Color.web("#B7DCE3"));
         g.fillRect(0, 0, 1280, 800);
      }

      g.restore();
   }

   /**
    * Returns the water color used by the background.
    *
    * @param night night used by the operation
    * @return the water color result
    */
   private Color getWaterColor(boolean night) {

      if (night) {
         return switch (location) {
            case SEA -> Color.web("#071D38");
            case RIVER -> Color.web("#102D39");
            default -> Color.web("#142D40");
         };
      }

      return switch (location) {
         case SEA -> Color.web("#176F91");
         case RIVER -> Color.web("#438F91");
         default -> Color.web("#28566E");
      };
   }

   /**
    * Draws the river layer using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param c camera supplying the viewport offset
    * @param i item or index being processed
    */
   private void drawRiverLayer(
           GraphicsContext g,
           Camera c,
           int i) {

      Image image = riverLayers[i];

      double width = image.getWidth() *
              800.0 / image.getHeight();

      double offset = Math.max(
              0,
              Math.min(
                      Math.max(0, width - 1280),
                      c.x * RIVER_FACTORS[i]
              )
      );

      g.drawImage(image, -offset, 0, width, 800);
   }

   /**
    * Draws the foreground using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param c camera supplying the viewport offset
    * @param activeTime current time-of-day setting
    */
   public void drawForeground(
           GraphicsContext g,
           Camera c,
           ActiveTime activeTime) {

      if (!riverSurface ||
              !java.util.Arrays.stream(riverLayers)
                      .allMatch(im -> im != null && !im.isError())) {
         return;
      }

      g.save();
      g.setImageSmoothing(false);

      if (activeTime == ActiveTime.NIGHT) {
         javafx.scene.effect.ColorAdjust dark =
                 new javafx.scene.effect.ColorAdjust();

         dark.setBrightness(-.35);
         g.setEffect(dark);
      }

      drawRiverLayer(g, c, 6);
      g.restore();
   }

   /**
    * Draws the layer using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param image image used by the operation
    * @param index zero-based index
    * @param cameraX camera x used by the operation
    * @param cameraY camera y used by the operation
    */
   private void drawLayer(
           GraphicsContext g,
           Image image,
           int index,
           double cameraX,
           double cameraY) {

      double worldHeight = underwater ? 2400 : 800;

      double baseScale = worldHeight / image.getHeight();
      double scale = baseScale * layerScales[index];

      if (scale <= 0) return;

      double drawWidth = image.getWidth() * scale;
      double drawHeight = image.getHeight() * scale;

      double anchorY;

      if (underwater) {
         anchorY = (index == 0 || index == 1)
                 ? 0 : 2160;
      } else {
         anchorY = index == 0 ? 0 : 520;
      }

      double positionY = anchorY
              - drawHeight * anchorY / worldHeight
              - cameraY
              + layerOffsetsY[index];

      double positionX = -cameraX + layerOffsetsX[index];

      double startX = positionX
              - Math.ceil(positionX / drawWidth) * drawWidth;

      for (double x = startX; x < 1280; x += drawWidth) {
         g.drawImage(
                 image,
                 x,
                 positionY,
                 drawWidth,
                 drawHeight
         );
      }
   }

   /**
    * Draws the surface using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param i item or index being processed
    * @param night night used by the operation
    */
   private void drawSurface(
           GraphicsContext g,
           int i,
           boolean night) {

      switch (i) {
         case 0 -> {
            g.setFill(night
                    ? Color.web("#101b38")
                    : Color.web("#b7dce3"));

            g.fillRect(0, 0, 3840, 800);

            g.setFill(night
                    ? Color.web("#f5e9b5")
                    : Color.web("#ffe49a"));

            g.fillOval(650, 90, 95, 95);
         }

         case 1 -> {
            g.setFill(Color.web("#8aafb2"));

            for (int x = -200; x < 3840; x += 530) {
               g.fillPolygon(
                       new double[]{x, x + 260, x + 580},
                       new double[]{520, 180, 520},
                       3
               );
            }
         }

         case 2, 3 -> {
            g.setFill(night
                    ? Color.web("#293d46")
                    : Color.web("#426e60"));

            drawTrees(g, 90, 180);
         }

         case 4 -> {
            g.setFill(night
                    ? Color.web("#183c54")
                    : Color.web("#629fa9"));

            g.fillRect(0, 520, 3840, 280);
         }
      }
   }

   /**
    * Draws the trees using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param step step used by the operation
    * @param height height in pixels
    */
   private void drawTrees(
           GraphicsContext g,
           int step,
           int height) {

      for (int x = -60; x < 3840; x += step) {

         double h = height + Math.floorMod(x * 7, 95);

         g.fillPolygon(
                 new double[]{x - 55, x, x + 55},
                 new double[]{520, 520 - h, 520},
                 3
         );
      }
   }

   /**
    * Draws the under using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param i item or index being processed
    * @param night night used by the operation
    */
   private void drawUnder(
           GraphicsContext g,
           int i,
           boolean night) {

      Color backgroundColor = getWaterColor(night);

      Color farTerrain;
      Color vegetation;
      Color seabed;

      switch (location) {

         case SEA -> {
            farTerrain = night
                    ? Color.web("#193F59")
                    : Color.web("#267A91");

            vegetation = night
                    ? Color.web("#174B50")
                    : Color.web("#277E70");

            seabed = night
                    ? Color.web("#343B4A")
                    : Color.web("#A89A78");
         }

         case RIVER -> {
            farTerrain = night
                    ? Color.web("#24434A")
                    : Color.web("#548B82");

            vegetation = night
                    ? Color.web("#17443C")
                    : Color.web("#397D59");

            seabed = night
                    ? Color.web("#353D3A")
                    : Color.web("#9C9974");
         }

         default -> {
            farTerrain = night
                    ? Color.web("#244B56")
                    : Color.web("#3F7980");

            vegetation = night
                    ? Color.web("#244C42")
                    : Color.web("#437D70");

            seabed = night
                    ? Color.web("#454B4A")
                    : Color.web("#9B9579");
         }
      }

      switch (i) {

         case 0 -> {
            g.setFill(new LinearGradient(
                    0, 0, 0, 2400,
                    false,
                    CycleMethod.NO_CYCLE,
                    new Stop[]{
                            new Stop(0, backgroundColor.brighter()),
                            new Stop(.4, backgroundColor),
                            new Stop(1, backgroundColor.darker())
                    }
            ));

            g.fillRect(0, 0, 3840, 2400);
         }

         case 1 -> {
            if (!night) {
               g.setFill(Color.rgb(220, 250, 225, .13));

               for (int x = 40; x < 3840; x += 430) {
                  g.fillPolygon(
                          new double[]{
                                  x, x + 75, x + 480, x + 410
                          },
                          new double[]{0, 0, 1350, 1350},
                          4
                  );
               }
            } else {
               // Faint moonlight underwater.
               g.setFill(Color.rgb(130, 175, 210, .06));

               for (int x = 100; x < 3840; x += 650) {
                  g.fillPolygon(
                          new double[]{
                                  x, x + 90, x + 390, x + 300
                          },
                          new double[]{0, 0, 1100, 1100},
                          4
                  );
               }
            }
         }

         case 2 -> {
            g.setFill(farTerrain);

            for (int x = -150; x < 3840; x += 390) {
               g.fillPolygon(
                       new double[]{
                               x, x + 130, x + 245, x + 420
                       },
                       new double[]{
                               2400,
                               1300 + Math.floorMod(x, 480),
                               1550 + Math.floorMod(x, 300),
                               2400
                       },
                       4
               );
            }
         }

         case 3 -> {
            g.setFill(vegetation);

            for (int x = 45; x < 3840; x += 155) {

               double h = 100 +
                       Math.floorMod(x * 11, 290);

               g.fillPolygon(
                       new double[]{
                               x - 30, x - 18, x + 3,
                               x + 30, x + 12
                       },
                       new double[]{
                               2130, 2130 - h, 2050,
                               2130 - h * .7, 2130
                       },
                       5
               );
            }
         }

         case 4 -> {
            g.setFill(seabed);
            g.fillRect(0, 2130, 3840, 270);

            g.setFill(seabed.darker());

            for (int x = 0; x < 3840; x += 47) {
               g.fillRect(
                       x,
                       2145 + Math.floorMod(x * 9, 240),
                       12,
                       4
               );
            }
         }
      }
   }

   /**
    * Draws the preview using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param x horizontal coordinate
    * @param y vertical coordinate
    * @param width width in pixels
    * @param height height in pixels
    * @param activeTime current time-of-day setting
    */
   public void drawPreview(
           GraphicsContext g,
           double x,
           double y,
           double width,
           double height,
           ActiveTime activeTime) {

      g.save();

      // Clip preview to its display area.
      g.beginPath();
      g.rect(x, y, width, height);
      g.clip();

      // Keep the original 1280 x 800 scene proportions.
      double scale = Math.max(width / 1280.0, height / 800.0);

      g.translate(
              x + (width - 1280.0 * scale) / 2.0,
              y + (height - 800.0 * scale) / 2.0
      );

      g.scale(scale, scale);

      Camera previewCamera = new Camera(3840.0, 800.0);
      previewCamera.snap(0.0, 400.0);

      // Use the same background layers as the actual Surface Scene.
      draw(g, previewCamera, activeTime);

      // Include the foreground layer for the preview.
      drawForeground(g, previewCamera, activeTime);

      g.restore();
   }
}
