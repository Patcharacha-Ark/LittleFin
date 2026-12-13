package littlefin.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/** Tracks and renders a frame from a sprite sheet. */
public final class SpriteAnimation {
   /** Source sprite sheet image. */
   private final Image sheet;
   /** Configured size of the object or entity. */
   private final int size;
   /** Number of animation frames. */
   private final int frames;
   /** Number of sprite sheet rows. */
   private final int rows;
   /** Animation frames per second. */
   private final double fps;
   /** Time used by this sprite animation. */
   private double time;

   /**
    * Creates a sprite animation with the supplied configuration.
    *
    * @param sheet sheet used by the operation
    * @param size configured object or tank size
    * @param frames frames used by the operation
    * @param rows rows used by the operation
    * @param fps fps used by the operation
    */
   public SpriteAnimation(Image sheet, int size, int frames, int rows, double fps) {
      this.sheet = sheet;
      this.size = size;
      this.frames = frames;
      this.rows = rows;
      this.fps = fps;
   }

   /**
    * Checks whether the animation image is available.
    *
    * @return true if the check succeeds; false otherwise
    */
   public boolean available() {
      return this.sheet != null && this.sheet.getWidth() >= this.size * this.frames && this.sheet.getHeight() >= this.size * this.rows;
   }

   /**
    * Advances the simulation or component state for the elapsed frame time.
    *
    * @param dt elapsed time in seconds
    * @param moving moving used by the operation
    */
   public void update(double dt, boolean moving) {
      this.time = moving ? (this.time + dt) % (this.frames / this.fps) : 0.0;
   }

   /**
    * Draws the  using the supplied rendering state.
    *
    * @param g graphics context used for drawing
    * @param row row used by the operation
    * @param x horizontal coordinate
    * @param y vertical coordinate
    * @param width width in pixels
    * @param height height in pixels
    */
   public void draw(GraphicsContext g, int row, double x, double y, double width, double height) {
      if (this.available()) {
         int frame = (int)(this.time * this.fps) % this.frames;
         g.drawImage(this.sheet, frame * this.size, Math.max(0, Math.min(this.rows - 1, row)) * this.size, this.size, this.size, x, y, width, height);
      }
   }
}
