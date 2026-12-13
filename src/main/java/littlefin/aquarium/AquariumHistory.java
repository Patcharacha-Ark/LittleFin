package littlefin.aquarium;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import littlefin.aquatic.AquaticSpecies;
import littlefin.aquatic.CatchBox;

/** Stores tank and inventory together so an undo cannot duplicate or lose fish. */
final class AquariumHistory {
    /** Maximum number of retained undo states. */
    private static final int LIMIT = 40;
    /**
     * Stores a tank snapshot and the associated inventory quantities.
     *
     * @param tanks array of aquarium slots
     * @param inventory captured species quantities associated with the snapshot
     */
    private record Snapshot(byte[] tanks, Map<AquaticSpecies, Integer> inventory) {}
    /** History of states available for undo. */
    private final Deque<Snapshot> undo = new ArrayDeque<>();
    /** History of states available for redo. */
    private final Deque<Snapshot> redo = new ArrayDeque<>();

    /**
     * Captures a copy of the current state for persistence or history.
     *
     * @param tanks array of aquarium slots
     * @param box inventory box used by the operation
     * @return the snapshot result
     */
    private Snapshot snapshot(Tank[] tanks, CatchBox box) {
        return new Snapshot(Store.snapshot(tanks), box == null ? null : box.items());
    }

    /**
     * Records the current tank and inventory state and clears the redo history.
     *
     * @param tanks array of aquarium slots
     * @param box inventory box used by the operation
     */
    void checkpoint(Tank[] tanks, CatchBox box) {
        undo.push(snapshot(tanks, box));
        while (undo.size() > LIMIT) undo.removeLast();
        redo.clear();
    }

    /**
     * Reconstructs a previous state from its snapshot.
     *
     * @param backwards whether to restore undo history instead of redo history
     * @param tanks array of aquarium slots
     * @param box inventory box used by the operation
     * @return the restored state, or null if the requested history is empty
     */
    Tank[] restore(boolean backwards, Tank[] tanks, CatchBox box) {
        Deque<Snapshot> source = backwards ? undo : redo;
        Deque<Snapshot> destination = backwards ? redo : undo;
        if (source.isEmpty()) return null;
        Snapshot previous = source.peek();
        if ((previous.inventory() == null) != (box == null)) return null;
        Tank[] restored = Store.restore(previous.tanks());
        Snapshot current = snapshot(tanks, box);
        if (box != null) box.restoreItems(previous.inventory());
        source.pop();
        destination.push(current);
        return restored;
    }

    /** Clears the stored state. */
    void clear() { undo.clear(); redo.clear(); }
}
