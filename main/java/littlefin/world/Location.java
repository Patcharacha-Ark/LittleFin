
package littlefin.world;

public enum Location {
   POND("pond"),
   RIVER("river"),
   SEA("sea"),
   HOME("home");

   public final String folder;

   Location(String folder) {
      this.folder = folder;
   }
}
