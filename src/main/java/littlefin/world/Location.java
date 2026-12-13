
package littlefin.world;

/** Identifies the available destinations and their asset folders. */
public enum Location {
   /** Defines the pond option. */
   POND("pond"),
   /** Defines the river option. */
   RIVER("river"),
   /** Defines the sea option. */
   SEA("sea"),
   /** Defines the home option. */
   HOME("home");

   /** Resource folder associated with the destination. */
   public final String folder;

   /**
    * Creates a location with the supplied configuration.
    *
    * @param folder folder used by the operation
    */
   Location(String folder) {
      this.folder = folder;
   }
}
