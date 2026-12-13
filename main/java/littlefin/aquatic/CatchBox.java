
package littlefin.aquatic;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public final class CatchBox {

   private final int capacity;

   private final EnumMap<AquaticSpecies, Integer> items =
           new EnumMap<>(AquaticSpecies.class);

   public CatchBox(int capacity) {
      this.capacity = capacity;
   }

   public int capacity() {
      return this.capacity;
   }

   public int size() {
      return this.items.values()
              .stream()
              .mapToInt(Integer::intValue)
              .sum();
   }

   public int count(AquaticSpecies species) {
      return this.items.getOrDefault(species, 0);
   }

   public boolean add(AquaticSpecies species) {
      if (this.size() >= this.capacity) {
         return false;
      }

      this.items.merge(species, 1, Integer::sum);
      return true;
   }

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

   public Map<AquaticSpecies, Integer> items() {
      return Collections.unmodifiableMap(
              new EnumMap<>(this.items)
      );
   }
}
