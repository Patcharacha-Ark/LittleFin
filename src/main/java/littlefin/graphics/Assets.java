package littlefin.graphics;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;

/** Loads and caches images from application resources. */
public final class Assets {
   /** Cache of previously loaded images. */
   private static final Map<String, Image> CACHE = new HashMap<>();

   /** Creates a assets instance. */
   private Assets() {
   }

   /**
    * Loads or retrieves the cached image for the supplied resource path.
    *
    * @param path resource path
    * @return the image result
    */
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
