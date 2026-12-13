
package littlefin.aquatic;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Stores captured species and quantities subject to a capacity limit. */
public final class CatchBox {

   /** Maximum number of items that can be stored. */
   private final int capacity;

   /** Collection of stored entries indexed by their identifier. */
   private final EnumMap<AquaticSpecies, Integer> items =
           new EnumMap<>(AquaticSpecies.class);

   /**
    * Creates a catch box with the supplied configuration.
    *
    * @param capacity capacity used by the operation
    */
   public CatchBox(int capacity) {
      this.capacity = capacity;
   }

   /**
    * Returns the maximum capacity of the storage box.
    *
    * @return the maximum number of specimens
    */
   public int capacity() {
      return this.capacity;
   }

   /**
    * Returns the total number of specimens in the storage box.
    *
    * @return the current size
    */
   public int size() {
      return this.items.values()
              .stream()
              .mapToInt(Integer::intValue)
              .sum();
   }

   /**
    * Returns the stored quantity of the specified species.
    *
    * @param species aquatic species involved in the operation
    * @return the quantity of the specified species
    */
   public int count(AquaticSpecies species) {
      return this.items.getOrDefault(species, 0);
   }

   /**
    * Attempts to add one specimen without exceeding box capacity.
    *
    * @param species aquatic species involved in the operation
    * @return true if a specimen was added; false if capacity was exhausted
    */
   public boolean add(AquaticSpecies species) {
      if (this.size() >= this.capacity) {
         return false;
      }

      this.items.merge(species, 1, Integer::sum);
      return true;
   }

   /**
    * Attempts to remove one specimen of the specified species.
    *
    * @param species aquatic species involved in the operation
    * @return true if a specimen was removed; false if none was available
    */
   public boolean remove(AquaticSpecies species) {
      int amount = this.count(species);

      if (amount <= 0) {
         return false;
      }

      if (amount == 1) {
         this.items.remove(species);
      } else {
         this.items.put(species, amount - 1);
      }

      return true;
   }
   /** Clears the stored state. */
   public void clear() {
      this.items.clear();
   }

   /**
    * Replaces inventory quantities with the supplied snapshot.
    *
    * @param snapshot snapshot used by the operation
    */
   public void restoreItems(Map<AquaticSpecies, Integer> snapshot) {
      EnumMap<AquaticSpecies, Integer> restored = new EnumMap<>(AquaticSpecies.class);
      long total = 0;
      for (var entry : snapshot.entrySet()) {
         if (entry.getKey() == null || entry.getValue() == null || entry.getValue() <= 0) {
            throw new IllegalArgumentException("Invalid inventory entry");
         }
         total += entry.getValue();
         restored.put(entry.getKey(), entry.getValue());
      }
      if (total > capacity) throw new IllegalArgumentException("Inventory exceeds capacity");
      items.clear();
      items.putAll(restored);
   }

   /**
    * Returns the stored species and their quantities.
    *
    * @return the current species-to-quantity mapping
    */
   public Map<AquaticSpecies, Integer> items() {
      return Collections.unmodifiableMap(
              new EnumMap<>(this.items)
      );
   }
}
