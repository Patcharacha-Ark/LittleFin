
package littlefin.scene;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import littlefin.aquatic.DiveSession;
import littlefin.core.InputManager;
import littlefin.core.SceneManager;
import littlefin.entity.Player;
import littlefin.graphics.*;
import littlefin.world.Location;

public final class UnderwaterScene implements GameView {

   private final SceneManager manager;
   private final InputManager input;
   private final Player player;
   private final Location location;
   private final Camera camera = new Camera(3840.0, 2400.0);
   private final ParallaxBackground background;
   private final DiveSession dive;
   private final AquapediaUI aquapedia;

   private static final double PLAYER_SIZE = 256.0;
   private static final double PLAYER_OFFSET_X = 0.0;
   private static final double PLAYER_OFFSET_Y = 0.0;

   private double time;

   // Oxygen warning
   private double oxygenWarningTimer = 0.0;
   private boolean oxygenWarningShown = false;

   private final Image[] swimAnimations = new Image[]{
           Assets.image("sprites/player/swim_right.gif"),
           Assets.image("sprites/player/swim_down_right.gif"),
           Assets.image("sprites/player/swim_down.gif"),
           Assets.image("sprites/player/swim_down_left.gif"),
           Assets.image("sprites/player/swim_left.gif"),
           Assets.image("sprites/player/swim_up_left.gif"),
           Assets.image("sprites/player/swim_up.gif"),
           Assets.image("sprites/player/swim_up_right.gif")
   };

   private final Image idleAnimation =
           Assets.image("sprites/player/idle.gif");

   public UnderwaterScene(
           SceneManager manager,
           InputManager input,
           double boatX,
           Location location) {

      this.manager = manager;
      this.input = input;
      this.location = location;

      this.player = new Player(boatX, 100.0);
      this.camera.snap(this.player.x, this.player.y);

      this.background = new ParallaxBackground(location, true);
      this.aquapedia = new AquapediaUI(manager, input);
      this.dive = new DiveSession(
              location,
              boatX,
              manager.catchBox(),
              manager.activeTime(),
              manager::getSpeciesTime,
              manager::recordDiscovery
      );
   }

   @Override
   public void update(double dt) {

      this.time += dt;
      this.aquapedia.update(false);
      this.player.update(
              this.input.horizontal(),
              this.input.vertical(),
              dt
      );

      this.dive.update(dt, this.player, this.input);

      // Oxygen warning timer
      int oxygen = this.dive.oxygen();

      if (oxygen <= 20 && oxygen > 0) {

         if (!this.oxygenWarningShown) {
            this.oxygenWarningShown = true;
            this.oxygenWarningTimer = 5.0;
         }

         this.oxygenWarningTimer = Math.max(
                 0.0,
                 this.oxygenWarningTimer - dt
         );

      } else {

         this.oxygenWarningShown = false;
         this.oxygenWarningTimer = 0.0;
      }

      this.camera.follow(
              this.player.x,
              this.player.y,
              dt
      );

      if (this.dive.dead()
              || (this.player.y <= 110.0
              && this.input.tap(KeyCode.SPACE))) {

         this.manager.surface();
      }
   }

   @Override
   public void render(GraphicsContext g) {

      g.setImageSmoothing(false);

      this.background.draw(g, this.camera);

      this.dive.renderWorld(g, this.camera);

      this.drawPlayer(g);

      this.dive.renderEffects(g, this.camera, this.player);

      Hud.draw(
              g,
              this.location + " / UNDERWATER",
              this.player.y <= 110.0
                      ? "WASD: swim | SPACE: return to boat"
                      : "WASD: swim | Swim up to return",
              String.format(
                      "Player %.0f, %.0f  Camera %.0f, %.0f",
                      this.player.x,
                      this.player.y,
                      this.camera.x,
                      this.camera.y
              ),
              this.manager.debug()
      );

      this.dive.renderHud(g);

      // Draw oxygen warning last so it appears above the game.
      this.drawOxygenWarning(g);
      // Draw Aquapedia above all underwater UI.
      this.aquapedia.render(g);
   }


   private void drawOxygenWarning(GraphicsContext g) {

      int oxygen = this.dive.oxygen();

      if (oxygen > 20 || oxygen <= 0) {
         return;
      }

      // Blink every 0.5 seconds
      boolean visible = ((int) (this.time * 2) % 2) == 0;

      if (!visible) {
         return;
      }

      g.save();
      g.setTextAlign(TextAlignment.CENTER);
      g.setTextBaseline(VPos.CENTER);

      if (this.oxygenWarningTimer > 0.0) {

         // First 5 seconds: center
         double centerX = g.getCanvas().getWidth() / 2.0;
         double centerY = g.getCanvas().getHeight() / 2.0;

         g.setFill(Color.rgb(0, 0, 0, 0.65));
         g.fillRoundRect(
                 centerX - 180,
                 centerY - 35,
                 360,
                 70,
                 15,
                 15
         );

         g.setFill(Color.RED);
         g.setFont(Font.font("Arial", 30));
         g.fillText("LOW OXYGEN!", centerX, centerY);

      } else {

         // After 5 seconds: top-right
         double x = g.getCanvas().getWidth() - 145;
         double y = 45;

         g.setFont(Font.font("Arial", 20));

         g.setFill(Color.rgb(0, 0, 0, 0.65));
         g.fillRoundRect(
                 x - 115,
                 y - 20,
                 230,
                 40,
                 10,
                 10
         );

         g.setFill(Color.RED);
         g.fillText("LOW OXYGEN!", x, y);
      }

      g.restore();
   }


   private boolean valid(Image im) {

      return im != null
              && !im.isError()
              && im.getWidth() > 0.0
              && im.getHeight() > 0.0;
   }

   private void drawPlayer(GraphicsContext g) {

      double x = this.player.x - this.camera.x + PLAYER_OFFSET_X;
      double y = this.player.y - this.camera.y + PLAYER_OFFSET_Y;

      Image im = !this.player.moving && this.valid(this.idleAnimation)
              ? this.idleAnimation
              : this.swimAnimations[
              Math.floorMod(this.player.direction, 8)
              ];

      if (!this.valid(im)) {
         im = this.swimAnimations[0];
      }

      if (this.valid(im)) {

         double scale = PLAYER_SIZE /
                 Math.max(im.getWidth(), im.getHeight());

         double w = im.getWidth() * scale;
         double h = im.getHeight() * scale;

         g.drawImage(
                 im,
                 Math.round(x - w / 2.0),
                 Math.round(y - h / 2.0),
                 w,
                 h
         );

      } else {

         g.save();

         g.translate(x, y);
         g.rotate(this.player.direction * 45);
         g.scale(4.0, 4.0);

         g.setFill(Color.web("#e7bd79"));
         g.fillRoundRect(
                 -20.0, -12.0, 36.0, 24.0, 8.0, 8.0
         );

         g.setFill(Color.web("#efd1ab"));
         g.fillOval(9.0, -11.0, 24.0, 22.0);

         g.setFill(Color.web("#284c60"));
         g.fillRect(24.0, -9.0, 10.0, 12.0);

         g.setFill(Color.web("#ccae63"));

         double kick = this.player.moving
                 ? Math.sin(this.time * 14.0) * 6.0
                 : 0.0;

         g.fillPolygon(
                 new double[]{-17.0, -35.0, -35.0},
                 new double[]{0.0, -11.0 + kick, 11.0 + kick},
                 3
         );

         g.restore();
      }
   }
}
