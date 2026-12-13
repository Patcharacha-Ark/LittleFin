package littlefin.aquatic;

/** Defines the aquarium capacity requirement of a living object. */
public interface Tankable {
   /**
    * Returns the aquarium capacity units occupied by the entity.
    *
    * @return the number of aquarium capacity units required
    */
   int getTankSpace();
}
