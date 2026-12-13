package littlefin.aquarium;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import littlefin.aquarium.Catalog.Item;
import littlefin.aquarium.Catalog.Kind;
import littlefin.aquarium.Catalog.Layer;
import littlefin.aquarium.Catalog.Size;
import littlefin.aquarium.Catalog.Water;
import static littlefin.config.GameConfig.clamp;

/** Stores aquarium configuration, substrate heights and placed objects. */
public final class Tank implements Serializable {
    /** Serialization version identifier used for save compatibility. */
    private static final long serialVersionUID = 2506584126643462539L;
    /** Number of horizontal substrate height samples. */
    private static final int SAND_COLUMNS = 48;
    /** Maximum substrate height as a fraction of tank height. */
    private static final double MAX_SAND_FRACTION = 0.35;

    /** Defines available substrate types and water compatibility. */
    public enum Substrate {
        /** Defines the natural sand option. */
        NATURAL_SAND,
        /** Defines the white sand option. */
        WHITE_SAND,
        /** Defines the aquasoil option. */
        AQUASOIL,
        /** Defines the black gravel option. */
        BLACK_GRAVEL,
        /** Defines the river gravel option. */
        RIVER_GRAVEL,
        /** Defines the coral sand option. */
        CORAL_SAND;

        /**
         * Checks compatibility with the requested water type.
         *
         * @param water water type to check or configure
         * @return true if the check succeeds; false otherwise
         */
        public boolean compatible(Water water) {
            return switch (this) {
                case AQUASOIL, RIVER_GRAVEL -> water == Water.FRESHWATER;
                case CORAL_SAND -> water == Water.SALTWATER;
                default -> true;
            };
        }
    }

    /** Stores the placement and simulation state of an aquarium object. */
    public static class ObjectInTank implements Serializable {
        /** Serialization version identifier used for save compatibility. */
        private static final long serialVersionUID = -6063219053504160169L;
        /** Unique catalog identifier. */
        public String id;
        /**
         * x: Horizontal position in world or local coordinates. y: Vertical position in world or local coordinates. scale: Object scale or the corresponding editor control. rotation: Object rotation or the corresponding editor control. health: Current health or oxygen state of the simulated object. phase: Phase offset used to vary animation or movement.
         */
        public double x, y, scale = 1, rotation, health = 100, phase;
        /** flip: Whether the sprite is mirrored horizontally. grounded: Whether the object is treated as ground dwelling. */
        public boolean flip, grounded;
        /** Rendering depth layer or its selection control. */
        public Layer layer;

        /**
         * Creates an object-in-tank with the supplied configuration.
         *
         * @param id catalog identifier
         * @param x horizontal coordinate
         * @param y vertical coordinate
         * @param layer rendering depth layer
         * @param grounded whether the object is associated with the ground
         */
        public ObjectInTank(String id, double x, double y, Layer layer, boolean grounded) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.layer = layer;
            this.grounded = grounded;
            phase = Math.random() * 6.28;
            flip = Math.random() < .5;
        }
    }

    /** Configured size of the object or entity. */
    private Size size;
    /** Water type or control used to select it. */
    private Water water;
    /** Substrate type or control used to select it. */
    private Substrate substrate = Substrate.NATURAL_SAND;
    /** Substrate height samples across the aquarium. */
    private double[] sand = new double[SAND_COLUMNS];
    /** Objects currently placed in the aquarium. */
    private ArrayList<ObjectInTank> objects = new ArrayList<>();

    /**
     * Creates a tank with the supplied configuration.
     *
     * @param size configured object or tank size
     * @param water water type to check or configure
     */
    public Tank(Size size, Water water) {
        this.size = Objects.requireNonNull(size);
        this.water = Objects.requireNonNull(water);
    }

    /**
     * Returns the size.
     *
     * @return the current size
     */
    public Size getSize() { return size; }
    /**
     * Returns the water.
     *
     * @return the water result
     */
    public Water getWater() { return water; }
    /**
     * Returns the substrate.
     *
     * @return the substrate result
     */
    public Substrate getSubstrate() { return substrate; }
    /**
     * Returns the number of substrate height samples.
     *
     * @return the sand column count result
     */
    public int getSandColumnCount() { return sand.length; }
    /**
     * Returns the substrate height at the specified column.
     *
     * @param index zero-based index
     * @return the sand height result
     */
    public double getSandHeight(int index) { return sand[index]; }
    /**
     * Returns a defensive copy of the substrate height array.
     *
     * @return a copy of the substrate height array
     */
    public double[] getSand() { return sand.clone(); }
    /**
     * Returns an unmodifiable view of the placed-object list.
     *
     * @return an unmodifiable view of the placed-object list
     */
    public List<ObjectInTank> getObjects() { return Collections.unmodifiableList(objects); }
    /**
     * Adds a non-null object to the tank object collection.
     *
     * @param object aquarium object being edited
     */
    public void addObject(ObjectInTank object) { objects.add(Objects.requireNonNull(object)); }
    /**
     * Removes the specified object from the tank collection if present.
     *
     * @param object aquarium object being edited
     */
    public void removeObject(ObjectInTank object) { objects.remove(object); }
    /**
     * Exchanges two objects in the rendering order.
     *
     * @param first index of the first object
     * @param second index of the second object
     */
    public void swapObjects(int first, int second) { Collections.swap(objects, first, second); }

    /**
     * Changes the substrate after checking compatibility with the tank water.
     *
     * @param substrate requested substrate type
     * @throws IllegalArgumentException if the substrate is incompatible with the water type
     * @throws NullPointerException if the substrate is null
     */
    public void setSubstrate(Substrate substrate) {
        if (!Objects.requireNonNull(substrate).compatible(water)) {
            throw new IllegalArgumentException("Incompatible substrate");
        }
        this.substrate = substrate;
    }

    /**
     * Converts a horizontal tank coordinate to a valid substrate column index.
     *
     * @param x horizontal coordinate
     * @return the sand column result
     */
    private int sandColumn(double x) {
        return (int) clamp(x / size.w * sand.length, 0, sand.length - 1);
    }

    /**
     * Calculates the ground height at a horizontal position and rendering layer.
     *
     * @param x horizontal coordinate
     * @param layer rendering depth layer
     * @return the ground result
     */
    public double ground(double x, Layer layer) {
        return size.h - sand[sandColumn(x)] - (layer == Layer.BACK ? 12 : layer == Layer.MIDDLE ? 6 : 0);
    }

    /**
     * Calculates capacity consumed by objects in the specified catalog category.
     *
     * @param catalog catalog used to resolve item metadata
     * @param kind catalog category to inspect
     * @return the used result
     */
    public int used(Catalog catalog, Kind kind) {
        return objects.stream().map(object -> catalog.items.get(object.id))
                .filter(Objects::nonNull).filter(item -> item.kind() == kind)
                .mapToInt(item -> item.animal() ? item.space() : 1).sum();
    }

    /**
     * Checks compatibility and capacity before placing a catalog item.
     *
     * @param item catalog item being processed
     * @param catalog catalog used to resolve item metadata
     * @return an empty string if placement is allowed, or a rejection message otherwise
     */
    public String canAdd(Item item, Catalog catalog) {
        if (item.animal() && !item.compatible(water)) return "Wrong water type";
        if (item.kind() == Kind.FISH && used(catalog, Kind.FISH) + item.space() > size.fish) return "Fish capacity full";
        if (item.kind() == Kind.CREATURE && used(catalog, Kind.CREATURE) + item.space() > size.creature) return "Creature capacity full";
        if (!item.animal() && used(catalog, Kind.PLANT) + used(catalog, Kind.DECOR) >= size.decor) return "Decoration capacity full";
        return "";
    }

    /**
     * Attempts to change water type without invalidating existing animals.
     *
     * @param newWater requested new water type
     * @param catalog catalog used to resolve item metadata
     * @return true if the requested water change succeeds; false otherwise
     */
    public boolean changeWater(Water newWater, Catalog catalog) {
        Objects.requireNonNull(newWater);
        if (objects.stream().map(object -> catalog.items.get(object.id)).filter(Objects::nonNull)
                .anyMatch(item -> item.animal() && !item.compatible(newWater))) return false;
        water = newWater;
        if (!substrate.compatible(water)) substrate = Substrate.NATURAL_SAND;
        return true;
    }

    /**
     * Updates aquarium living-object health and movement for the elapsed time.
     *
     * @param catalog catalog used to resolve item metadata
     * @param deltaTime elapsed time in seconds
     */
    public void tick(Catalog catalog, double deltaTime) {
        for (ObjectInTank object : objects) {
            Item item = catalog.items.get(object.id);
            if (item == null) continue;
            if (item.living() && object.health > 0) {
                object.health = clamp(object.health + (item.compatible(water) ? 2 : -5) * deltaTime, 0, 100);
            }
            if (!item.animal() || object.health <= 0) continue;
            object.phase += deltaTime;
            double speed = item.speed();
            switch (item.movement()) {
                case "STATIONARY" -> speed = 0;
                case "HOVER" -> speed *= .35;
                case "ERRATIC" -> speed *= .8 + .5 * Math.sin(object.phase * 3);
                case "BOTTOM_DWELLING" -> speed *= .5;
                default -> { }
            }
            double margin = Math.min(size.w / 2.0, item.w() * object.scale / 2);
            object.x += (object.flip ? -1 : 1) * speed * deltaTime;
            if (object.x < margin) { object.x = margin; object.flip = false; }
            if (object.x > size.w - margin) { object.x = size.w - margin; object.flip = true; }
            if (object.grounded) {
                object.y = ground(object.x, object.layer);
            } else {
                object.y += Math.sin(object.phase * 1.8) * 12 * deltaTime;
                double top = Math.min(item.h() / 2.0, size.h / 2.0);
                object.y = Math.max(top, Math.min(object.y, ground(object.x, object.layer) - top));
            }
        }
    }

    /**
     * Adjusts substrate heights near the specified horizontal position.
     *
     * @param x horizontal coordinate
     * @param amount signed amount to add or remove
     */
    public void sculpt(double x, double amount) {
        int center = sandColumn(x);
        for (int column = Math.max(0, center - 2); column <= Math.min(sand.length - 1, center + 2); column++) {
            sand[column] = clamp(sand[column] + amount / (1 + Math.abs(center - column)), 0, size.h * MAX_SAND_FRACTION);
        }
    }
}
