package littlefin.aquarium;

import littlefin.aquarium.Catalog.Item;
import littlefin.aquarium.Catalog.Layer;
import littlefin.aquarium.Tank.ObjectInTank;
import littlefin.aquatic.AquaticSpecies;
import littlefin.aquatic.CatchBox;
import static littlefin.config.GameConfig.clamp;

/** Performs aquarium editing operations independently of JavaFX controls. */
final class AquariumEditorController {
    /** Catalog used by this aquarium editor controller. */
    private final Catalog catalog;
    /**
     * Creates an aquarium editor controller with the supplied configuration.
     *
     * @param catalog catalog used to resolve item metadata
     */
    AquariumEditorController(Catalog catalog) { this.catalog = catalog; }

    /**
     * Finds the topmost aquarium object at the specified position.
     *
     * @param tank target aquarium
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @return the topmost matching object, or null if none is found
     */
    ObjectInTank hitTest(Tank tank, double x, double y) {
  ObjectInTank selected = null;

  for (int layerIndex = 2; layerIndex >= 0 && selected == null; layerIndex--) {

   for (int objectIndex = tank.getObjects().size() - 1; objectIndex >= 0; objectIndex--) {

    var object = tank.getObjects().get(objectIndex);

    if (object.layer.ordinal() != layerIndex) continue;

    Item item = catalog.items.get(object.id);

    if (item == null) continue;
    double width = AquariumRenderer.drawW(object, item);
    double height = AquariumRenderer.drawH(object, item);
    double centerY = AquariumRenderer.cy(tank, object, item);

    double angle = Math.toRadians(-object.rotation);

    double dx = x - object.x;
    double dy = y - centerY;

    double localX = dx * Math.cos(angle)
            - dy * Math.sin(angle);

    double localY = dx * Math.sin(angle)
            + dy * Math.cos(angle);

    if (Math.abs(localX) <= width / 2
            && Math.abs(localY) <= height / 2) {

     selected = object;
     break;
    }
   }
  }

  return selected;
    }

    /**
     * Attempts to place an item and transfers an animal from the boat inventory when required.
     *
     * @param tank target aquarium
     * @param item catalog item being processed
     * @param x horizontal coordinate
     * @param y vertical coordinate
     * @param layer rendering depth layer
     * @param boatBox boat inventory supplying captured animals
     * @param species aquatic species involved in the operation
     * @return the placed object, or null if placement fails
     */
    ObjectInTank place(Tank tank, Item item, double x, double y, Layer layer,
                       CatchBox boatBox, AquaticSpecies species) {
        if (!tank.canAdd(item, catalog).isEmpty()) return null;
        boolean grounded = !item.animal() || item.movement().equals("BOTTOM_DWELLING")
                || item.movement().equals("STATIONARY");
        ObjectInTank object = new ObjectInTank(item.id(), x, y, layer, grounded);
        if (species != null && (boatBox == null || !boatBox.remove(species))) return null;
        tank.addObject(object);
        return object;
    }

    /**
     * Updates the position and movement state according to the supplied inputs.
     *
     * @param tank target aquarium
     * @param object aquarium object being edited
     * @param x horizontal coordinate
     * @param y vertical coordinate
     */
    void move(Tank tank, ObjectInTank object, double x, double y) {
        object.x = clamp(x, 0, tank.getSize().w);
        object.y = clamp(y, 0, tank.getSize().h);
    }
}
