package littlefin.aquarium;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import littlefin.aquarium.Catalog.Item;
import littlefin.aquarium.Catalog.Kind;
import littlefin.aquarium.Catalog.Water;
import littlefin.aquarium.Tank.ObjectInTank;

/** Draws substrate, objects, selection and health indicators. */
final class AquariumRenderer {
    /** Catalog used by this aquarium renderer. */
    private final Catalog catalog;
    /** Sprites used by this aquarium renderer. */
    private final Sprites sprites;
    /**
     * Creates an aquarium renderer with the supplied configuration.
     *
     * @param catalog catalog used to resolve item metadata
     * @param sprites sprites used by the operation
     */
    AquariumRenderer(Catalog catalog, Sprites sprites) {
        this.catalog = catalog;
        this.sprites = sprites;
    }
 /**
  * Computes the rendering depth for an aquarium layer.
  *
  * @param o o used by the operation
  * @return the depth result
  */
 static double depth(ObjectInTank o) {
  return switch (o.layer) {
   case BACK -> .80;
   case MIDDLE -> 1;
   case FRONT -> 1.10;
  };
 }

 /**
  * Calculates the rendered object width.
  *
  * @param o o used by the operation
  * @param i item or index being processed
  * @return the draw w result
  */
 static double drawW(ObjectInTank o, Item i) {
  return i.w() * o.scale * depth(o);
 }

 /**
  * Calculates the rendered object height.
  *
  * @param o o used by the operation
  * @param i item or index being processed
  * @return the draw h result
  */
 static double drawH(ObjectInTank o, Item i) {
  return i.h() * o.scale * depth(o);
 }

 /**
  * Calculates the vertical drawing coordinate of an aquarium object.
  *
  * @param t t used by the operation
  * @param o o used by the operation
  * @param i item or index being processed
  * @return the cy result
  */
 static double cy(Tank t, ObjectInTank o, Item i) {

  if (!i.animal()) {
   return o.y;
  }

  return o.grounded
          ? t.ground(o.x, o.layer) - drawH(o, i) / 2
          : o.y;
 }

 /**
  * Draws the sand using the supplied rendering state.
  *
  * @param g graphics context used for drawing
  * @param t t used by the operation
  */
 void drawSand(GraphicsContext g, Tank t) {

  Color col = Color.web(
          switch (t.getSubstrate()) {
           case NATURAL_SAND -> "#c9b58c";
           case WHITE_SAND, CORAL_SAND -> "#e5dfc9";
           case AQUASOIL -> "#78614d";
           case BLACK_GRAVEL -> "#58625e";
           case RIVER_GRAVEL -> "#9d9787";
          }
  );

  int columns = t.getSandColumnCount();

  double width = t.getSize().w;
  double height = t.getSize().h;

  double columnWidth = width / columns;
  double step = 3.0;

  g.setFill(col);

  for (double x = 0; x < width; x += step) {

   double position = x / columnWidth - 0.5;

   position = Math.max(
           0,
           Math.min(columns - 1, position)
   );

   int left = (int) Math.floor(position);
   int right = Math.min(left + 1, columns - 1);

   double fraction = position - left;

   double h = t.getSandHeight(left)
           + (t.getSandHeight(right) - t.getSandHeight(left)) * fraction;

   h = Math.max(0, Math.min(height, h));
   h = Math.round(h / step) * step;
   h = Math.min(height, h);

   g.fillRect(
           x,
           height - h,
           Math.min(step, width - x),
           h
   );
  }
 }

 /**
  * Draws the object using the supplied rendering state.
  *
  * @param g graphics context used for drawing
  * @param t t used by the operation
  * @param o o used by the operation
  * @param selected selected used by the operation
  * @param relax relax used by the operation
  */
 void drawObject(
         GraphicsContext g,
         Tank t,
         ObjectInTank o, ObjectInTank selected, boolean relax
 ) {

  Item i = catalog.items.get(o.id);

  if (i == null) return;

  double w = drawW(o, i);
  double h = drawH(o, i);
  double y = cy(t, o, i);

  g.save();

  g.translate(o.x, y);
  g.rotate(o.rotation);

  if (o.flip) {
   g.scale(-1, 1);
  }

  if (o.health < 100) {

   ColorAdjust fx = new ColorAdjust();

   fx.setSaturation(
           -(100 - o.health) / 100
   );

   fx.setBrightness(
           -.25 * (100 - o.health) / 100
   );

   g.setEffect(fx);
  }

  Image img = sprites.get(i.path());

  if (img != null) {

   double s = Math.min(
           w / img.getWidth(),
           h / img.getHeight()
   );

   double iw = img.getWidth() * s;
   double ih = img.getHeight() * s;

   g.drawImage(
           img,
           -iw / 2,
           o.grounded ? h / 2 - ih : -ih / 2,
           iw,
           ih
   );

  } else {
   fallback(g, i, w, h, o);
  }

  g.setEffect(null);

  if (selected == o && !relax) {

   g.setStroke(Color.web("#fff6cc"));
   g.setLineWidth(1.5);
   g.setLineDashes(5, 3);

   g.strokeRect(
           -w / 2,
           -h / 2,
           w,
           h
   );

   g.setLineDashes();
  }

  g.restore();

  if (o.health < 100 && !relax) {

   g.setFill(Color.web("#883f37"));

   g.fillText(
           o.health == 0
                   ? "Dead"
                   : (int) o.health + "%",
           o.x - 15,
           y - h / 2 - 4
   );
  }
 }

 /**
  * Draws a substitute graphic when an item sprite is unavailable.
  *
  * @param g graphics context used for drawing
  * @param i item or index being processed
  * @param w width in pixels
  * @param h height in pixels
  * @param o o used by the operation
  */
 void fallback(
         GraphicsContext g,
         Item i,
         double w,
         double h,
         ObjectInTank o
 ) {

  if (i.kind() == Kind.PLANT) {

   g.setFill(
           Color.web(
                   o.health == 0
                           ? "#8e7961"
                           : i.water() == Water.SALTWATER
                           ? "#b77d94"
                           : "#527f58"
           )
   );

   for (int k = 0; k < 7; k++) {

    double x = (k - 3) * w / 8;

    g.fillPolygon(
            new double[]{
                    -w * .05,
                    x - w * .08,
                    x,
                    x + w * .08,
                    w * .05
            },
            new double[]{
                    h / 2,
                    -h * .1,
                    -h / 2 + (k % 3) * h * .13,
                    -h * .1,
                    h / 2
            },
            5
    );
   }

  } else if (i.kind() == Kind.DECOR) {

   g.setFill(Color.web("#7b8a83"));

   g.fillPolygon(
           new double[]{
                   -w / 2,
                   -w * .4,
                   -w * .12,
                   w * .25,
                   w / 2,
                   w * .4
           },
           new double[]{
                   h / 2,
                   -h * .1,
                   -h / 2,
                   -h * .35,
                   0,
                   h / 2
           },
           6
   );

   g.setFill(Color.web("#aab5a6"));

   g.fillPolygon(
           new double[]{
                   -w * .4,
                   -w * .12,
                   w * .25,
                   0
           },
           new double[]{
                   -h * .1,
                   -h / 2,
                   -h * .35,
                   0
           },
           4
   );

  } else {

   g.setFill(
           Color.hsb(
                   Math.floorMod(i.name().hashCode(), 360),
                   .43,
                   .9
           )
   );

   g.fillOval(
           -w * .32,
           -h * .22,
           w * .72,
           h * .44
   );

   g.fillPolygon(
           new double[]{
                   -w * .22,
                   -w * .5,
                   -w * .5
           },
           new double[]{
                   0,
                   -h * .24,
                   h * .24
           },
           3
   );

   g.setFill(Color.web("#263d40"));

   g.fillOval(
           w * .21,
           -h * .09,
           Math.max(2, w * .06),
           Math.max(2, h * .06)
   );
  }
 }
}
