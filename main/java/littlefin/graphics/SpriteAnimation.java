package littlefin.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public final class SpriteAnimation {
   private final Image sheet;
   private final int size;
   private final int frames;
   private final int rows;
   private final double fps;
   private double time;

   public SpriteAnimation(Image sheet, int size, int frames, int rows, double fps) {
      this.sheet = sheet;
      this.size = size;
      this.frames = frames;
      this.rows = rows;
      this.fps = fps;
   }

   public boolean available() {
      return this.sheet != null && this.sheet.getWidth() >= this.size * this.frames && this.sheet.getHeight() >= this.size * this.rows;
   }

   public void update(double dt, boolean moving) {
      this.time = moving ? (this.time + dt) % (this.frames / this.fps) : 0.0;
   }

   public void draw(GraphicsContext g, int row, double x, double y, double width, double height) {
      if (this.available()) {
         int frame = (int)(this.time * this.fps) % this.frames;
         g.drawImage(this.sheet, frame * this.size, Math.max(0, Math.min(this.rows - 1, row)) * this.size, this.size, this.size, x, y, width, height);
      }
   }
}
