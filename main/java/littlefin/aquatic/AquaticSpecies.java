package littlefin.aquatic;

import java.util.Locale;
import littlefin.world.Location;

public enum AquaticSpecies {
   PEA_PUFFER("Pea Pufferfish", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.ERRATIC, ActiveTime.DAY, 65.0, 90.0, 0.12, 0.48, 5, 10),
   CELESTIAL_PEARL_DANIO(
      "Celestial Pearl Danio", Location.RIVER, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.DAY, 48.0, 65.0, 0.08, 0.38, 8, 0
   ),
   BETTA("Betta", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.HOVER, ActiveTime.DAY, 82.0, 65.0, 0.06, 0.4, 4, 12),
   AROWANA("Arowana", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.SLOW_GLIDE, ActiveTime.NIGHT, 180.0, 92.0, 0.08, 0.44, 2, 22),
   DORADO("Dorado", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.ERRATIC, ActiveTime.DAY, 150.0, 145.0, 0.3, 0.7, 3, 20),
   ARAPAIMA("Arapaima", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.SLOW_GLIDE, ActiveTime.NIGHT, 220.0, 75.0, 0.4, 0.86, 2, 30),
   PALE_CHUB("Pale Chub", Location.RIVER, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.ALL_DAY, 60.0, 95.0, 0.12, 0.55, 8, 0),
   GUPPY("Guppy", Location.RIVER, false, Temperament.PASSIVE, Movement.SCHOOLING, ActiveTime.ALL_DAY, 44.0, 68.0, 0.06, 0.4, 10, 0),
   GOLDEN_TROUT("Golden Trout", Location.RIVER, false, Temperament.SKITTISH, Movement.NORMAL, ActiveTime.DAY, 105.0, 110.0, 0.25, 0.65, 4, 0),
   SWEETFISH("Sweetfish", Location.RIVER, false, Temperament.PASSIVE, Movement.NORMAL, ActiveTime.DAY, 72.0, 90.0, 0.22, 0.7, 5, 0),
   RAINBOWFISH("Rainbowfish", Location.RIVER, false, Temperament.PASSIVE, Movement.SCHOOLING, ActiveTime.DAY, 72.0, 85.0, 0.18, 0.6, 6, 0),
   NEON_TETRA("Neon Tetra", Location.RIVER, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.ALL_DAY, 42.0, 72.0, 0.25, 0.64, 12, 0),
   DWARF_SHRIMP("Dwarf Shrimp", Location.RIVER, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 44.0, 28.0, 0.88, 0.98, 6, 0),
   MITTEN_CRAB("Mitten Crab", Location.RIVER, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.NIGHT, 92.0, 38.0, 0.88, 0.98, 4, 0),
   GOLDEN_APPLE_SNAIL(
      "Golden Apple Snail", Location.RIVER, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 54.0, 12.0, 0.88, 0.98, 5, 0
   ),
   KOI("Koi", Location.POND, false, Temperament.PASSIVE, Movement.SLOW_GLIDE, ActiveTime.ALL_DAY, 115.0, 65.0, 0.1, 0.65, 6, 0),
   GOLDFISH("Goldfish", Location.POND, false, Temperament.PASSIVE, Movement.NORMAL, ActiveTime.ALL_DAY, 70.0, 58.0, 0.06, 0.5, 8, 0),
   GOLDFISH_VARIANT_2("Goldfish Variant 2", Location.POND, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.DAY, 76.0, 45.0, 0.12, 0.55, 5, 0),
   GOLDFISH_VARIANT_3("Goldfish Variant 3", Location.POND, false, Temperament.PASSIVE, Movement.SLOW_GLIDE, ActiveTime.NIGHT, 80.0, 45.0, 0.18, 0.58, 4, 0),
   FRESHWATER_POM_POM_CRAB(
      "Freshwater Pom-Pom Crab", Location.POND, true, Temperament.AGGRESSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 70.0, 42.0, 0.86, 0.98, 4, 12
   ),
   DWARF_CRAYFISH("Dwarf Crayfish", Location.POND, true, Temperament.AGGRESSIVE, Movement.BOTTOM_DWELLING, ActiveTime.NIGHT, 78.0, 48.0, 0.86, 0.98, 4, 15),
   PINK_RAMSHORN_SNAIL(
      "Pink Ramshorn Snail", Location.POND, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 44.0, 10.0, 0.88, 0.98, 5, 0
   ),
   BALLOON_MOLLY("Balloon Molly", Location.POND, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.DAY, 62.0, 52.0, 0.12, 0.6, 6, 0),
   ROSY_BARB("Rosy Barb", Location.POND, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.ALL_DAY, 60.0, 80.0, 0.2, 0.62, 8, 0),
   MICKEY_MOUSE_PLATY("Mickey Mouse Platy", Location.POND, false, Temperament.PASSIVE, Movement.SCHOOLING, ActiveTime.DAY, 55.0, 65.0, 0.12, 0.55, 6, 0),
   HONEY_GOURAMI("Honey Gourami", Location.POND, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.DAY, 65.0, 45.0, 0.08, 0.45, 5, 0),
   WHITE_CLOUD_MINNOW("White Cloud Minnow", Location.POND, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.ALL_DAY, 44.0, 85.0, 0.15, 0.55, 10, 0),
   FRESHWATER_ANGELFISH(
      "Freshwater Angelfish", Location.POND, false, Temperament.AGGRESSIVE, Movement.SLOW_GLIDE, ActiveTime.DAY, 112.0, 65.0, 0.25, 0.75, 4, 15
   ),
   PEARL_GOURAMI("Pearl Gourami", Location.POND, false, Temperament.AGGRESSIVE, Movement.HOVER, ActiveTime.NIGHT, 95.0, 68.0, 0.12, 0.55, 4, 14),
   FLOWERHORN_CICHLID("Flowerhorn Cichlid", Location.POND, false, Temperament.AGGRESSIVE, Movement.ERRATIC, ActiveTime.ALL_DAY, 140.0, 110.0, 0.35, 0.85, 3, 25),
   CLOWNFISH("Clownfish", Location.SEA, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.ALL_DAY, 65.0, 50.0, 0.12, 0.55, 7, 0),
   SURGEONFISH("Surgeonfish", Location.SEA, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.DAY, 90.0, 100.0, 0.15, 0.65, 7, 0),
   BUTTERFLYFISH("Butterflyfish", Location.SEA, false, Temperament.PASSIVE, Movement.NORMAL, ActiveTime.DAY, 88.0, 65.0, 0.15, 0.65, 6, 0),
   HARLEQUIN_SHRIMP("Harlequin Shrimp", Location.SEA, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 55.0, 25.0, 0.88, 0.98, 5, 0),
   ZEBRA_TURKEYFISH("Zebra Turkeyfish", Location.SEA, false, Temperament.AGGRESSIVE, Movement.HOVER, ActiveTime.NIGHT, 130.0, 60.0, 0.35, 0.85, 3, 22),
   RIBBON_EEL("Ribbon Eel", Location.SEA, false, Temperament.AGGRESSIVE, Movement.ERRATIC, ActiveTime.NIGHT, 150.0, 85.0, 0.5, 0.88, 3, 20),
   LONGNOSE_HAWKFISH("Longnose Hawkfish", Location.SEA, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.DAY, 80.0, 48.0, 0.42, 0.82, 4, 0),
   UMBRELLA_OCTOPUS("Umbrella Octopus", Location.SEA, true, Temperament.PASSIVE, Movement.SLOW_GLIDE, ActiveTime.NIGHT, 95.0, 35.0, 0.65, 0.9, 3, 0),
   NAPOLEON_FISH("Napoleon Fish", Location.SEA, false, Temperament.AGGRESSIVE, Movement.SLOW_GLIDE, ActiveTime.DAY, 210.0, 85.0, 0.25, 0.75, 2, 28),
   SEA_STAR("Sea Star", Location.SEA, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 66.0, 8.0, 0.88, 0.98, 5, 0),
   SEAHORSE("Seahorse", Location.SEA, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.ALL_DAY, 65.0, 32.0, 0.25, 0.7, 5, 0),
   SEA_URCHIN("Sea Urchin", Location.SEA, true, Temperament.AGGRESSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 60.0, 10.0, 0.88, 0.98, 5, 12),
   SEA_ANEMONE("Sea Anemone", Location.SEA, true, Temperament.PASSIVE, Movement.STATIONARY, ActiveTime.ALL_DAY, 82.0, 0.0, 0.88, 0.98, 5, 0),
   SCALLOP("Scallop", Location.SEA, true, Temperament.PASSIVE, Movement.STATIONARY, ActiveTime.ALL_DAY, 62.0, 0.0, 0.88, 0.98, 5, 0),
   SPIDER_CRAB("Spider Crab", Location.SEA, true, Temperament.AGGRESSIVE, Movement.BOTTOM_DWELLING, ActiveTime.NIGHT, 155.0, 45.0, 0.88, 0.98, 3, 25);

   public final String displayName;
   public final Location habitat;
   public final boolean creature;
   public final Temperament temperament;
   public final Movement movement;
   public final ActiveTime activeTime;
   public final double size;
   public final double speed;
   public final double minDepth;
   public final double maxDepth;
   public final int population;
   public final int damage;

   AquaticSpecies(
      String name,
      Location habitat,
      boolean creature,
      Temperament temperament,
      Movement movement,
      ActiveTime activeTime,
      double size,
      double speed,
      double minDepth,
      double maxDepth,
      int population,
      int damage
   ) {
      this.displayName = name;
      this.habitat = habitat;
      this.creature = creature;
      this.temperament = temperament;
      this.movement = movement;
      this.activeTime = activeTime;
      this.size = size;
      this.speed = speed;
      this.minDepth = minDepth;
      this.maxDepth = maxDepth;
      this.population = population;
      this.damage = damage;
   }

   public String spritePath() {
      return "sprites/" + (this.creature ? "creature" : "fish") + "/" + this.habitat.folder + "/" + this.name().toLowerCase(Locale.ROOT) + ".gif";
   }

   public WeaponType requiredWeapon() {
      return this.temperament == Temperament.AGGRESSIVE ? WeaponType.NET_GUN : WeaponType.HAND_NET;
   }
}
