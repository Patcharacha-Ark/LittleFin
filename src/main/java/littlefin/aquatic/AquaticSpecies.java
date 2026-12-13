package littlefin.aquatic;

import java.util.Locale;
import littlefin.world.Location;

/** Defines species metadata, habitats, movement and capture requirements. */
public enum AquaticSpecies {
   /** Defines the pea puffer option. */
   PEA_PUFFER("Pea Pufferfish", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.ERRATIC, ActiveTime.DAY, 65.0, 90.0, 0.12, 0.48, 5, 10),
   /** Defines the celestial pearl danio option. */
   CELESTIAL_PEARL_DANIO(
      "Celestial Pearl Danio", Location.RIVER, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.DAY, 48.0, 65.0, 0.08, 0.38, 8, 0
   ),
   /** Defines the betta option. */
   BETTA("Betta", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.HOVER, ActiveTime.DAY, 82.0, 65.0, 0.06, 0.4, 4, 12),
   /** Defines the arowana option. */
   AROWANA("Arowana", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.SLOW_GLIDE, ActiveTime.NIGHT, 180.0, 92.0, 0.08, 0.44, 2, 22),
   /** Defines the dorado option. */
   DORADO("Dorado", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.ERRATIC, ActiveTime.DAY, 150.0, 145.0, 0.3, 0.7, 3, 20),
   /** Defines the arapaima option. */
   ARAPAIMA("Arapaima", Location.RIVER, false, Temperament.AGGRESSIVE, Movement.SLOW_GLIDE, ActiveTime.NIGHT, 220.0, 75.0, 0.4, 0.86, 2, 30),
   /** Defines the pale chub option. */
   PALE_CHUB("Pale Chub", Location.RIVER, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.ALL_DAY, 60.0, 95.0, 0.12, 0.55, 8, 0),
   /** Defines the guppy option. */
   GUPPY("Guppy", Location.RIVER, false, Temperament.PASSIVE, Movement.SCHOOLING, ActiveTime.ALL_DAY, 44.0, 68.0, 0.06, 0.4, 10, 0),
   /** Defines the golden trout option. */
   GOLDEN_TROUT("Golden Trout", Location.RIVER, false, Temperament.SKITTISH, Movement.NORMAL, ActiveTime.DAY, 105.0, 110.0, 0.25, 0.65, 4, 0),
   /** Defines the sweetfish option. */
   SWEETFISH("Sweetfish", Location.RIVER, false, Temperament.PASSIVE, Movement.NORMAL, ActiveTime.DAY, 72.0, 90.0, 0.22, 0.7, 5, 0),
   /** Defines the rainbowfish option. */
   RAINBOWFISH("Rainbowfish", Location.RIVER, false, Temperament.PASSIVE, Movement.SCHOOLING, ActiveTime.DAY, 72.0, 85.0, 0.18, 0.6, 6, 0),
   /** Defines the neon tetra option. */
   NEON_TETRA("Neon Tetra", Location.RIVER, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.ALL_DAY, 42.0, 72.0, 0.25, 0.64, 12, 0),
   /** Defines the dwarf shrimp option. */
   DWARF_SHRIMP("Dwarf Shrimp", Location.RIVER, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 44.0, 28.0, 0.88, 0.98, 6, 0),
   /** Defines the mitten crab option. */
   MITTEN_CRAB("Mitten Crab", Location.RIVER, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.NIGHT, 92.0, 38.0, 0.88, 0.98, 4, 0),
   /** Defines the golden apple snail option. */
   GOLDEN_APPLE_SNAIL(
      "Golden Apple Snail", Location.RIVER, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 54.0, 12.0, 0.88, 0.98, 5, 0
   ),
   /** Defines the koi option. */
   KOI("Koi", Location.POND, false, Temperament.PASSIVE, Movement.SLOW_GLIDE, ActiveTime.ALL_DAY, 115.0, 65.0, 0.1, 0.65, 6, 0),
   /** Defines the goldfish option. */
   GOLDFISH("Goldfish", Location.POND, false, Temperament.PASSIVE, Movement.NORMAL, ActiveTime.ALL_DAY, 70.0, 58.0, 0.06, 0.5, 8, 0),
   /** Defines the goldfish variant 2 option. */
   GOLDFISH_VARIANT_2("Goldfish Variant 2", Location.POND, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.DAY, 76.0, 45.0, 0.12, 0.55, 5, 0),
   /** Defines the goldfish variant 3 option. */
   GOLDFISH_VARIANT_3("Goldfish Variant 3", Location.POND, false, Temperament.PASSIVE, Movement.SLOW_GLIDE, ActiveTime.NIGHT, 80.0, 45.0, 0.18, 0.58, 4, 0),
   /** Defines the freshwater pom pom crab option. */
   FRESHWATER_POM_POM_CRAB(
      "Freshwater Pom-Pom Crab", Location.POND, true, Temperament.AGGRESSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 70.0, 42.0, 0.86, 0.98, 4, 12
   ),
   /** Defines the dwarf crayfish option. */
   DWARF_CRAYFISH("Dwarf Crayfish", Location.POND, true, Temperament.AGGRESSIVE, Movement.BOTTOM_DWELLING, ActiveTime.NIGHT, 78.0, 48.0, 0.86, 0.98, 4, 15),
   /** Defines the pink ramshorn snail option. */
   PINK_RAMSHORN_SNAIL(
      "Pink Ramshorn Snail", Location.POND, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 44.0, 10.0, 0.88, 0.98, 5, 0
   ),
   /** Defines the balloon molly option. */
   BALLOON_MOLLY("Balloon Molly", Location.POND, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.DAY, 62.0, 52.0, 0.12, 0.6, 6, 0),
   /** Defines the rosy barb option. */
   ROSY_BARB("Rosy Barb", Location.POND, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.ALL_DAY, 60.0, 80.0, 0.2, 0.62, 8, 0),
   /** Defines the mickey mouse platy option. */
   MICKEY_MOUSE_PLATY("Mickey Mouse Platy", Location.POND, false, Temperament.PASSIVE, Movement.SCHOOLING, ActiveTime.DAY, 55.0, 65.0, 0.12, 0.55, 6, 0),
   /** Defines the honey gourami option. */
   HONEY_GOURAMI("Honey Gourami", Location.POND, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.DAY, 65.0, 45.0, 0.08, 0.45, 5, 0),
   /** Defines the white cloud minnow option. */
   WHITE_CLOUD_MINNOW("White Cloud Minnow", Location.POND, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.ALL_DAY, 44.0, 85.0, 0.15, 0.55, 10, 0),
   /** Defines the freshwater angelfish option. */
   FRESHWATER_ANGELFISH(
      "Freshwater Angelfish", Location.POND, false, Temperament.AGGRESSIVE, Movement.SLOW_GLIDE, ActiveTime.DAY, 112.0, 65.0, 0.25, 0.75, 4, 15
   ),
   /** Defines the pearl gourami option. */
   PEARL_GOURAMI("Pearl Gourami", Location.POND, false, Temperament.AGGRESSIVE, Movement.HOVER, ActiveTime.NIGHT, 95.0, 68.0, 0.12, 0.55, 4, 14),
   /** Defines the flowerhorn cichlid option. */
   FLOWERHORN_CICHLID("Flowerhorn Cichlid", Location.POND, false, Temperament.AGGRESSIVE, Movement.ERRATIC, ActiveTime.ALL_DAY, 140.0, 110.0, 0.35, 0.85, 3, 25),
   /** Defines the clownfish option. */
   CLOWNFISH("Clownfish", Location.SEA, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.ALL_DAY, 65.0, 50.0, 0.12, 0.55, 7, 0),
   /** Defines the surgeonfish option. */
   SURGEONFISH("Surgeonfish", Location.SEA, false, Temperament.SKITTISH, Movement.SCHOOLING, ActiveTime.DAY, 90.0, 100.0, 0.15, 0.65, 7, 0),
   /** Defines the butterflyfish option. */
   BUTTERFLYFISH("Butterflyfish", Location.SEA, false, Temperament.PASSIVE, Movement.NORMAL, ActiveTime.DAY, 88.0, 65.0, 0.15, 0.65, 6, 0),
   /** Defines the harlequin shrimp option. */
   HARLEQUIN_SHRIMP("Harlequin Shrimp", Location.SEA, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 55.0, 25.0, 0.88, 0.98, 5, 0),
   /** Defines the zebra turkeyfish option. */
   ZEBRA_TURKEYFISH("Zebra Turkeyfish", Location.SEA, false, Temperament.AGGRESSIVE, Movement.HOVER, ActiveTime.NIGHT, 130.0, 60.0, 0.35, 0.85, 3, 22),
   /** Defines the ribbon eel option. */
   RIBBON_EEL("Ribbon Eel", Location.SEA, false, Temperament.AGGRESSIVE, Movement.ERRATIC, ActiveTime.NIGHT, 150.0, 85.0, 0.5, 0.88, 3, 20),
   /** Defines the longnose hawkfish option. */
   LONGNOSE_HAWKFISH("Longnose Hawkfish", Location.SEA, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.DAY, 80.0, 48.0, 0.42, 0.82, 4, 0),
   /** Defines the umbrella octopus option. */
   UMBRELLA_OCTOPUS("Umbrella Octopus", Location.SEA, true, Temperament.PASSIVE, Movement.SLOW_GLIDE, ActiveTime.NIGHT, 95.0, 35.0, 0.65, 0.9, 3, 0),
   /** Defines the napoleon fish option. */
   NAPOLEON_FISH("Napoleon Fish", Location.SEA, false, Temperament.AGGRESSIVE, Movement.SLOW_GLIDE, ActiveTime.DAY, 210.0, 85.0, 0.25, 0.75, 2, 28),
   /** Defines the sea star option. */
   SEA_STAR("Sea Star", Location.SEA, true, Temperament.PASSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 66.0, 8.0, 0.88, 0.98, 5, 0),
   /** Defines the seahorse option. */
   SEAHORSE("Seahorse", Location.SEA, false, Temperament.PASSIVE, Movement.HOVER, ActiveTime.ALL_DAY, 65.0, 32.0, 0.25, 0.7, 5, 0),
   /** Defines the sea urchin option. */
   SEA_URCHIN("Sea Urchin", Location.SEA, true, Temperament.AGGRESSIVE, Movement.BOTTOM_DWELLING, ActiveTime.ALL_DAY, 60.0, 10.0, 0.88, 0.98, 5, 12),
   /** Defines the sea anemone option. */
   SEA_ANEMONE("Sea Anemone", Location.SEA, true, Temperament.PASSIVE, Movement.STATIONARY, ActiveTime.ALL_DAY, 82.0, 0.0, 0.88, 0.98, 5, 0),
   /** Defines the scallop option. */
   SCALLOP("Scallop", Location.SEA, true, Temperament.PASSIVE, Movement.STATIONARY, ActiveTime.ALL_DAY, 62.0, 0.0, 0.88, 0.98, 5, 0),
   /** Defines the spider crab option. */
   SPIDER_CRAB("Spider Crab", Location.SEA, true, Temperament.AGGRESSIVE, Movement.BOTTOM_DWELLING, ActiveTime.NIGHT, 155.0, 45.0, 0.88, 0.98, 3, 25);

   /** Human-readable species name. */
   public final String displayName;
   /** Location in which the species occurs. */
   public final Location habitat;
   /** Whether the species is classified as a creature rather than a fish. */
   public final boolean creature;
   /** Behavioral response to nearby players. */
   public final Temperament temperament;
   /** Movement pattern assigned to the object or species. */
   public final Movement movement;
   /** Configured or currently selected time of activity. */
   public final ActiveTime activeTime;
   /** Configured size of the object or entity. */
   public final double size;
   /** Configured movement speed. */
   public final double speed;
   /** Minimum preferred depth as a fraction of the seabed depth. */
   public final double minDepth;
   /** Maximum preferred depth as a fraction of the seabed depth. */
   public final double maxDepth;
   /** Number of entities requested when spawning this species. */
   public final int population;
   /** Damage inflicted by the species on contact. */
   public final int damage;

   /**
    * Creates an aquatic species with the supplied configuration.
    *
    * @param name display name or resource name
    * @param habitat habitat used by the operation
    * @param creature whether the species is classified as a creature
    * @param temperament behavioral category of the species
    * @param movement movement pattern of the species
    * @param activeTime current time-of-day setting
    * @param size configured object or tank size
    * @param speed configured movement speed
    * @param minDepth minimum depth as a fraction of the seabed depth
    * @param maxDepth maximum depth as a fraction of the seabed depth
    * @param population number of entities to spawn
    * @param damage damage amount associated with the species
    */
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

   /**
    * Builds the resource path for the species sprite.
    *
    * @return the resource path of the species sprite
    */
   public String spritePath() {
      return "sprites/" + (this.creature ? "creature" : "fish") + "/" + this.habitat.folder + "/" + this.name().toLowerCase(Locale.ROOT) + ".gif";
   }

   /**
    * Returns the capture weapon required by this species.
    *
    * @return the required weapon result
    */
   public WeaponType requiredWeapon() {
      return this.temperament == Temperament.AGGRESSIVE ? WeaponType.NET_GUN : WeaponType.HAND_NET;
   }
}
