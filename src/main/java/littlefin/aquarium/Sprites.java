package littlefin.aquarium;
import javafx.scene.image.Image;import java.util.Map;
import java.util.HashMap;import java.nio.file.Path;
import java.nio.file.Files;import java.awt.image.BufferedImage;import javax.imageio.ImageIO;import javafx.embed.swing.SwingFXUtils;
/** Loads and caches aquarium sprite resources. */
public final class Sprites {
 /** Cache of previously loaded sprites. */
 private final Map<String,Image> cache=new HashMap<>();
 /**
  * Loads or retrieves the cached sprite for the supplied path.
  *
  * @param path resource path
  * @return the  result
  */
 public Image get(String path){if(cache.containsKey(path))return cache.get(path);Image result=null;try{var external=Path.of("src/main/resources",path);var url=Files.exists(external)?external.toUri().toURL():Sprites.class.getResource("/"+path);if(url!=null){if(path.endsWith(".png")){BufferedImage b=ImageIO.read(url);int x0=b.getWidth(),y0=b.getHeight(),x1=-1,y1=-1;for(int y=0;y<b.getHeight();y++)for(int x=0;x<b.getWidth();x++)if((b.getRGB(x,y)>>>24)>0){x0=Math.min(x0,x);y0=Math.min(y0,y);x1=Math.max(x1,x);y1=Math.max(y1,y);}if(x1>=x0)result=SwingFXUtils.toFXImage(b.getSubimage(x0,y0,x1-x0+1,y1-y0+1),null);}else result=new Image(url.toExternalForm(),false);}}catch(Exception e){System.err.println(path+": "+e.getMessage());}if(result!=null&&result.isError())result=null;cache.put(path,result);return result;}
}
