package littlefin.aquarium;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Defines aquarium item metadata and loads the available catalog. */
public final class Catalog {
    /** Identifies the water compatibility of an aquarium item or tank. */
    public enum Water { /** Defines the freshwater option. */
    FRESHWATER,
        /** Defines the saltwater option. */
        SALTWATER,
        /** Defines the any option. */
        ANY }
    /** Categorizes aquarium catalog entries. */
    public enum Kind { /** Defines the plant option. */
    PLANT,
        /** Defines the decor option. */
        DECOR,
        /** Defines the fish option. */
        FISH,
        /** Defines the creature option. */
        CREATURE }
    /** Defines the depth order of aquarium objects. */
    public enum Layer { /** Defines the back option. */
    BACK,
        /** Defines the middle option. */
        MIDDLE,
        /** Defines the front option. */
        FRONT }
    /** Defines tank dimensions and capacity limits. */
    public enum Size {
        /** Defines the small option. */
        SMALL(480, 300, 8, 5, 25, 40),
        /** Defines the medium option. */
        MEDIUM(720, 420, 16, 10, 50, 55),
        /** Defines the large option. */
        LARGE(960, 540, 30, 20, 100, 70);
        /**
         * w: Width in pixels. h: Height in pixels. fish: Capacity allocated to fish. creature: Whether the species is classified as a creature rather than a fish. decor: Capacity allocated to decoration. sand: Substrate height samples across the aquarium.
         */
        public final int w, h, fish, creature, decor, sand;
        /**
         * Creates a size with the supplied configuration.
         *
         * @param width width in pixels
         * @param height height in pixels
         * @param fishCapacity fish capacity used by the operation
         * @param creatureCapacity creature capacity used by the operation
         * @param decorCapacity decor capacity used by the operation
         * @param sandCapacity sand capacity used by the operation
         */
        Size(int width, int height, int fishCapacity, int creatureCapacity, int decorCapacity, int sandCapacity) {
            w = width; h = height; fish = fishCapacity;
            creature = creatureCapacity; decor = decorCapacity; sand = sandCapacity;
        }
    }
    /**
     * Describes a catalog entry and its rendering and compatibility metadata.
     *
     * @param id catalog identifier
     * @param name display name or resource name
     * @param kind catalog category to inspect
     * @param water water type to check or configure
     * @param w width in pixels
     * @param h height in pixels
     * @param layer rendering depth layer
     * @param path resource path
     * @param movement movement pattern of the species
     * @param speed configured movement speed
     * @param space capacity units occupied by the item
     */
    public record Item(String id, String name, Kind kind, Water water, int w, int h,
                       Layer layer, String path, String movement, double speed, int space) {
        /**
         * Checks whether the catalog item is a living organism.
         *
         * @return true if the check succeeds; false otherwise
         */
        public boolean living() { return kind != Kind.DECOR; }
        /**
         * Checks whether the item represents a fish or creature.
         *
         * @return true if the check succeeds; false otherwise
         */
        public boolean animal() { return kind == Kind.FISH || kind == Kind.CREATURE; }
        /**
         * Checks compatibility with the requested water type.
         *
         * @param tankWater tank water used by the operation
         * @return true if the check succeeds; false otherwise
         */
        public boolean compatible(Water tankWater) { return water == Water.ANY || water == tankWater; }
    }
    /** Collection of stored entries indexed by their identifier. */
    public final Map<String, Item> items = new LinkedHashMap<>();

    /** Creates a catalog instance. */
    public Catalog() {
        plant("java_moss", "Java Moss", 100, 50, Layer.FRONT, Water.FRESHWATER);
        plant("dwarf_hairgrass", "Dwarf Hairgrass", 64, 70, Layer.FRONT, Water.FRESHWATER);
        plant("monte_carlo", "Monte Carlo", 90, 40, Layer.FRONT, Water.FRESHWATER);
        plant("anubias_nana", "Anubias Nana", 110, 100, Layer.MIDDLE, Water.FRESHWATER);
        plant("java_fern", "Java Fern", 130, 160, Layer.MIDDLE, Water.FRESHWATER);
        plant("bucephalandra", "Bucephalandra", 95, 85, Layer.MIDDLE, Water.FRESHWATER);
        plant("cryptocoryne", "Cryptocoryne", 120, 130, Layer.MIDDLE, Water.FRESHWATER);
        plant("rotala", "Rotala", 100, 220, Layer.BACK, Water.FRESHWATER);
        plant("vallisneria", "Vallisneria", 85, 260, Layer.BACK, Water.FRESHWATER);
        plant("amazon_sword", "Amazon Sword", 170, 230, Layer.BACK, Water.FRESHWATER);
        plant("sea_lettuce", "Sea Lettuce", 110, 85, Layer.FRONT, Water.SALTWATER);
        plant("halimeda", "Halimeda", 100, 130, Layer.MIDDLE, Water.SALTWATER);
        plant("caulerpa", "Caulerpa", 100, 170, Layer.MIDDLE, Water.SALTWATER);
        plant("star_polyps", "Green Star Polyps", 110, 65, Layer.FRONT, Water.SALTWATER);
        plant("mushroom_coral", "Mushroom Coral", 95, 70, Layer.FRONT, Water.SALTWATER);
        plant("zoanthid", "Zoanthid", 120, 85, Layer.FRONT, Water.SALTWATER);
        plant("acropora", "Acropora", 170, 210, Layer.BACK, Water.SALTWATER);
        plant("sea_fan", "Sea Fan", 160, 230, Layer.BACK, Water.SALTWATER);
        decor("seiryu_stone", "Seiryu Stone", 160, 140);
        decor("dragon_stone", "Dragon Stone", 150, 180);
        decor("river_pebbles", "River Pebbles", 100, 55);
        decor("driftwood", "Driftwood", 240, 200);
        decor("lava_rock", "Lava Rock", 130, 110);
        decor("reef_rock", "Reef Rock", 220, 170);
        decor("ceramic_cave", "Ceramic Cave", 140, 100);
        decor("seashell", "Seashell", 55, 40);
        decor("treasure_chest", "Treasure Chest", 110, 85);
        loadSpecies();
    }

    /** Loads aquatic species definitions into the aquarium catalog. */
    private void loadSpecies() {
        try (var input = Catalog.class.getResourceAsStream("/species.csv")) {
            if (input == null) throw new IOException("Missing species.csv");
            try (var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                reader.readLine();
                for (String line; (line = reader.readLine()) != null; ) {
                    String[] columns = line.split(",", -1);
                    int width = Math.max(26, (int) (Double.parseDouble(columns[7]) * .85));
                    Kind kind = columns[2].equals("fish") ? Kind.FISH : Kind.CREATURE;
                    String id = columns[3];
                    Water water = columns[1].equals("SEA") ? Water.SALTWATER : Water.FRESHWATER;
                    items.put(id, new Item(id, columns[0], kind, water, width, width,
                            Layer.MIDDLE, id, columns[5], Double.parseDouble(columns[8]) * .55,
                            Math.max(1, (int) Math.ceil(width / 65.0))));
                }
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Registers a plant catalog entry with the supplied metadata.
     *
     * @param id catalog identifier
     * @param name display name or resource name
     * @param width width in pixels
     * @param height height in pixels
     * @param layer rendering depth layer
     * @param water water type to check or configure
     */
    private void plant(String id, String name, int width, int height, Layer layer, Water water) {
        items.put(id, new Item(id, name, Kind.PLANT, water, width, height, layer,
                "assets/aquarium/plants/" + id + ".png", "STATIONARY", 0, 0));
    }

    /**
     * Registers a decoration catalog entry with the supplied metadata.
     *
     * @param id catalog identifier
     * @param name display name or resource name
     * @param width width in pixels
     * @param height height in pixels
     */
    private void decor(String id, String name, int width, int height) {
        items.put(id, new Item(id, name, Kind.DECOR, Water.ANY, width, height, Layer.MIDDLE,
                "assets/aquarium/decor/" + id + ".png", "STATIONARY", 0, 0));
    }
}
