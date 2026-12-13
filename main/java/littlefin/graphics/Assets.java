package littlefin.graphics;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;

public final class Assets {
   private static final Map<String, Image> CACHE = new HashMap<>();

   private Assets() {
   }

   public static Image image(String path) {
      if (CACHE.containsKey(path)) {
         return CACHE.get(path);
      }

      Image image = null;

      try (InputStream stream = Assets.class.getResourceAsStream("/assets/" + path)) {
         if (stream != null) {
            Image candidate = new Image(stream);
            if (!candidate.isError()) {
               image = candidate;
            }
         }
      } catch (Exception e) {
         System.err.println("Asset: " + path + " " + e.getMessage());
      }

      CACHE.put(path, image);
      return image;
   }
}
