
package littlefin.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

import littlefin.aquatic.ActiveTime;
import littlefin.world.Location;

public final class ParallaxBackground {

   private final boolean underwater;
   private final Image[] layers = new Image[5];

   private final double[] factors;
   private final double[] layerScales;
   private final double[] layerOffsetsX;
   private final double[] layerOffsetsY;

   public ParallaxBackground(Location location, boolean underwater) {

      this.underwater = underwater;

      String[] names = underwater
              ? new String[]{
              "01_background",
              "02_light",
              "03_terrain_far",
              "04_vegetation",
              "05_lakebed"
      }
              : new String[]{
              "01_sky",
              "02_mountains",
              "03_forest_far",
              "04_shore",
              "05_water"
      };

      this.factors = underwater
              ? new double[]{0.0, 0.1, 0.25, 0.55, 1.0}
              : new double[]{0.0, 0.15, 0.35, 0.65, 1.0};

      this.layerScales = underwater
              ? new double[]{1.0, 1.0, 0.5, 0.5, 0.5}
              : new double[]{1.0, 1.0, 1.0, 1.0, 1.0};

      this.layerOffsetsX = new double[5];
      this.layerOffsetsY = new double[5];

      for (int i = 0; i < 5; i++) {

         String path = "environments/"
                 + location.folder + "/"
                 + (underwater ? "underwater" : "surface")
                 + "/" + names[i] + ".png";

         this.layers[i] = Assets.image(path);
      }
   }

   // Keep compatibility with existing scenes.
   public void draw(GraphicsContext g, Camera c) {
      draw(g, c, ActiveTime.DAY);
   }

   // Draw background according to selected time.

   public void draw(GraphicsContext g, Camera c, ActiveTime activeTime) {
      boolean night = !underwater && activeTime == ActiveTime.NIGHT;
      boolean hasLoadedImage = false;

      g.save();
      g.setImageSmoothing(false);

      g.setFill(Color.web(
              underwater ? "#28566E" :
                      night ? "#101b38" : "#B7DCE3"
      ));
      g.fillRect(0, 0, 1280, 800);

      for (int i = 0; i < 5; i++) {
         double cameraX = c.x * factors[i];
         double cameraY = underwater ? c.y : 0;
         Image image = layers[i];

         if (image != null && !image.isError()
                 && image.getWidth() > 0 && image.getHeight() > 0) {

            drawLayer(g, image, i, cameraX, cameraY);
            hasLoadedImage = true;

         } else {
            g.save();
            g.translate(-cameraX, -cameraY);

            if (underwater) {
               drawUnder(g, i);
            } else {
               drawSurface(g, i, night);
            }

            g.restore();
         }
      }

      // Darken image-based surface backgrounds at night.
      if (night && hasLoadedImage) {
         g.setFill(Color.rgb(8, 15, 40, 0.45));
         g.fillRect(0, 0, 1280, 800);
      }

      g.restore();
   }


   private void drawLayer(
           GraphicsContext g,
           Image image,
           int index,
           double cameraX,
           double cameraY) {

      double worldHeight = underwater ? 2400.0 : 800.0;

      double originalWidth = image.getWidth();
      double originalHeight = image.getHeight();

      double baseScale = worldHeight / originalHeight;
      double scale = baseScale * layerScales[index];

      if (scale <= 0.0) {
         return;
      }

      double drawWidth = originalWidth * scale;
      double drawHeight = originalHeight * scale;

      double anchorY;

      if (underwater) {
         anchorY = switch (index) {
            case 0, 1 -> 0.0;
            default -> 2160.0;
         };
      } else {
         anchorY = index == 0 ? 0.0 : 520.0;
      }

      double anchorRatio = anchorY / worldHeight;

      double positionY = anchorY
              - drawHeight * anchorRatio
              - cameraY
              + layerOffsetsY[index];

      double positionX = -cameraX + layerOffsetsX[index];

      double startX = positionX
              - Math.ceil(positionX / drawWidth) * drawWidth;

      for (double x = startX; x < 1280.0; x += drawWidth) {
         g.drawImage(image, x, positionY, drawWidth, drawHeight);
      }
   }

   // SURFACE BACKGROUND

   private void drawSurface(
           GraphicsContext g,
           int i,
           boolean night) {

      switch (i) {

         // SKY
         case 0:

            g.setFill(night
                    ? Color.web("#101b38")
                    : Color.web("#b7dce3"));

            g.fillRect(0, 0, 3840, 800);

            if (night) {

               // Stars
               g.setFill(Color.web("#fff2bd"));

               for (int x = 80; x < 3840; x += 173) {

                  double y = 35 + Math.floorMod(x * 13, 210);

                  g.fillRect(x, y, 4, 4);
               }

               // Moon
               g.setFill(Color.web("#f5e9b5"));
               g.fillOval(650, 75, 90, 90);

               g.setFill(Color.web("#101b38"));
               g.fillOval(680, 55, 90, 90);

            } else {

               // Sun
               g.setFill(Color.web("#ffe49a"));
               g.fillOval(650, 90, 95, 95);

               // Clouds
               g.setFill(Color.web("#edf2df"));

               for (int x = 100; x < 3840; x += 440) {
                  g.fillRect(x, 90, 140, 24);
                  g.fillRect(x + 30, 72, 80, 24);
               }
            }

            break;

         // MOUNTAINS
         case 1:

            g.setFill(night
                    ? Color.web("#35445d")
                    : Color.web("#8aafb2"));

            for (int x = -200; x < 3840; x += 530) {

               g.fillPolygon(
                       new double[]{x, x + 260, x + 580},
                       new double[]{
                               520,
                               130 + (x + 200) % 130,
                               520
                       },
                       3
               );
            }

            break;

         // DISTANT FOREST
         case 2:

            g.setFill(night
                    ? Color.web("#293d46")
                    : Color.web("#729b89"));

            g.fillRect(0, 470, 3840, 50);

            drawTrees(g, night, 65, 130);

            break;

         // NEAR FOREST
         case 3:

            g.setFill(night
                    ? Color.web("#192e32")
                    : Color.web("#426e60"));

            g.fillRect(0, 470, 3840, 50);

            drawTrees(g, night, 110, 205);

            break;

         // WATER
         case 4:

            g.setFill(night
                    ? Color.web("#183c54")
                    : Color.web("#629fa9"));

            g.fillRect(0, 520, 3840, 280);

            g.setFill(night
                    ? Color.web("#668ba7")
                    : Color.web("#9bc8c9"));

            for (int x = 0; x < 3840; x += 85) {

               double y = 542 + Math.floorMod(x * 17, 240);

               g.fillRect(x, y, 38, 3);
            }

            if (night) {

               // Moonlight reflection
               g.setFill(Color.rgb(210, 220, 235, 0.35));

               for (int x = 650; x < 850; x += 35) {
                  g.fillRect(x, 545 + (x % 5) * 35, 18, 4);
               }
            }

            break;
      }
   }

   private void drawTrees(
           GraphicsContext g,
           boolean night,
           int step,
           int baseHeight) {

      for (int x = -60; x < 3840; x += step) {

         double h = baseHeight + Math.floorMod(x * 7, 95);

         g.fillPolygon(
                 new double[]{x - 55, x, x + 55},
                 new double[]{520, 520 - h, 520},
                 3
         );
      }
   }

   // UNDERWATER BACKGROUND
   // Preserves the existing underwater fallback.

   private void drawUnder(GraphicsContext g, int i) {

      switch (i) {

         case 0:

            g.setFill(new LinearGradient(
                    0, 0, 0, 2400,
                    false,
                    CycleMethod.NO_CYCLE,
                    new Stop[]{
                            new Stop(0, Color.web("#83c5c5")),
                            new Stop(0.35, Color.web("#559fae")),
                            new Stop(1, Color.web("#28566e"))
                    }
            ));

            g.fillRect(0, 0, 3840, 2400);
            break;

         case 1:

            g.setFill(Color.rgb(220, 250, 225, 0.13));

            for (int x = 40; x < 3840; x += 430) {

               g.fillPolygon(
                       new double[]{x, x + 75, x + 480, x + 410},
                       new double[]{0, 0, 1350, 1350},
                       4
               );
            }

            break;

         case 2:

            g.setFill(Color.web("#3f7980"));

            for (int x = -150; x < 3840; x += 390) {

               g.fillPolygon(
                       new double[]{x, x + 130, x + 245, x + 420},
                       new double[]{
                               2400,
                               1300 + Math.floorMod(x, 480),
                               1550 + Math.floorMod(x, 300),
                               2400
                       },
                       4
               );
            }

            break;

         case 3:

            g.setFill(Color.web("#437d70"));

            for (int x = 45; x < 3840; x += 155) {

               double h = 100 + Math.floorMod(x * 11, 290);

               g.fillPolygon(
                       new double[]{
                               x - 30, x - 18, x + 3,
                               x + 30, x + 12
                       },
                       new double[]{
                               2130, 2130 - h, 2050,
                               2130 - h * 0.7, 2130
                       },
                       5
               );
            }

            break;

         case 4:

            g.setFill(Color.web("#9b9579"));
            g.fillRect(0, 2130, 3840, 270);

            g.setFill(Color.web("#777d69"));

            for (int x = 0; x < 3840; x += 47) {
               g.fillRect(
                       x,
                       2145 + Math.floorMod(x * 9, 240),
                       12,
                       4
               );
            }

            break;
      }
   }
}
