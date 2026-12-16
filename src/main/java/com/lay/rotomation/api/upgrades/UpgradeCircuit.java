package com.lay.rotomation.api.upgrades;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Definition of a circuit layout: its size and its built-in parts. Immutable and safe to share, like an Item.
 * <p>
 * Naming scheme (the same split as Item / ItemStack):
 * <ul>
 *   <li>{@link UpgradeCircuit}: the circuit definition, shared by every machine of that kind</li>
 *   <li>{@link CircuitBoard}: the circuit of ONE machine, holds that machine's state</li>
 *   <li>{@link UpgradeChip}: the chip definition (shape, parts), shared</li>
 *   <li>{@link ChipInstance}: ONE chip placed on ONE board; two chips of the same type are two instances</li>
 * </ul>
 */
public class UpgradeCircuit {

    private final int width;
    private final int height;
    private final String id;

    private final Map<Vector2i, CircuitPart> builtInParts;

    protected UpgradeCircuit(int width, int height, String id, Map<Vector2i, CircuitPart> builtInParts) {
        requireSize(width, height);
        this.width = width;
        this.height = height;
        this.id = Objects.requireNonNull(id, "id");

        // Copy the map AND its keys: Vector2i is mutable, and a mutated key breaks a HashMap.
        this.builtInParts = copyOf(builtInParts);
        this.builtInParts.keySet().forEach(pos -> requireInside(width, height, pos.x, pos.y));
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public String getId() {
        return id;
    }

    public @Nullable CircuitPart getPartAt(Vector2i vector) {
        return builtInParts.get(vector);
    }

    public @Nullable CircuitPart getPartAt(int x, int y) {
        return builtInParts.get(new Vector2i(x, y));
    }

    public Map<Vector2i, CircuitPart> getAllBuiltInParts() {
        return copyOf(builtInParts);
    }

    public CircuitBoard createBoard() {
        return new CircuitBoard(this);
    }

    private static Map<Vector2i, CircuitPart> copyOf(Map<Vector2i, CircuitPart> source) {
        Map<Vector2i, CircuitPart> copy = new HashMap<>();
        source.forEach((pos, part) -> copy.put(new Vector2i(pos), part));
        return copy;
    }

    private static void requireSize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Circuit size must be positive, got " + width + "x" + height);
        }
    }

    private static void requireInside(int width, int height, int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            throw new IllegalArgumentException(
                    "Position (" + x + ", " + y + ") is outside the " + width + "x" + height + " circuit");
        }
    }

    public static class Builder {

        public static Builder create(int width, int height, String id) {
            return new Builder(width, height, id);
        }

        private final int width;
        private final int height;
        private final String id;

        private final Map<Vector2i, CircuitPart> builtInParts = new HashMap<>();

        private Builder(int width, int height, String id) {
            requireSize(width, height);
            this.width = width;
            this.height = height;
            this.id = Objects.requireNonNull(id, "id");
        }

        /** The circuit gets its own copy, so reusing this builder afterwards cannot change a built circuit. */
        public UpgradeCircuit build() {
            return new UpgradeCircuit(width, height, id, builtInParts);
        }

        public Builder addPart(Vector2i pos, CircuitPart part) {
            requireInside(width, height, pos.x, pos.y);
            builtInParts.put(new Vector2i(pos), Objects.requireNonNull(part, "part"));
            return this;
        }

        public Builder addPart(int x, int y, CircuitPart part) {
            return addPart(new Vector2i(x, y), part);
        }

    }

    /**
     * One chip placed on one board, like an ItemStack is one stack of an Item.
     * The UpgradeChip is shared; everything that belongs to this particular placement lives here
     * (where it is, which cells it owns, and any per-chip state you add later, e.g. wear or settings).
     * Equality is by identity, so two chips of the same type placed twice are two different instances.
     */
    public static final class ChipInstance {
        private final UpgradeChip chip;
        private final int originX;     // board cell of the chip's top-left corner
        private final int originY;
        private final int coreX;       // board cell of the chip's core
        private final int coreY;
        private final List<Vector2i> cells;   // board cells this instance occupies

        private ChipInstance(UpgradeChip chip, int originX, int originY, int coreX, int coreY, List<Vector2i> cells) {
            this.chip = chip;
            this.originX = originX;
            this.originY = originY;
            this.coreX = coreX;
            this.coreY = coreY;
            this.cells = List.copyOf(cells);
        }

        /** The shared chip definition. */
        public UpgradeChip getChip() {
            return chip;
        }

        public int getOriginX() {
            return originX;
        }

        public int getOriginY() {
            return originY;
        }

        /** Board position of this chip's core. */
        public Vector2i getCorePos() {
            return new Vector2i(coreX, coreY);
        }

        /** Copies of the board cells this chip covers. */
        public List<Vector2i> getOccupiedCells() {
            List<Vector2i> copy = new ArrayList<>(cells.size());
            cells.forEach(cell -> copy.add(new Vector2i(cell)));
            return copy;
        }

        public boolean occupies(int x, int y) {
            for (Vector2i cell : cells) {
                if (cell.x == x && cell.y == y) return true;
            }
            return false;
        }
    }

    // Unique for each machine/thing that uses it
    public static class CircuitBoard {

        private final UpgradeCircuit circuit;
        private final BoardPart[][] parts;        // what is in each cell (built-in parts and chip parts)
        private final ChipInstance[][] owners;    // which chip instance owns each cell (null for built-in/empty)
        private final Set<ChipInstance> chips = new LinkedHashSet<>();
        private final Map<MachineUpgrade, Double> upgrades = new HashMap<>();

        private CircuitBoard(UpgradeCircuit circuit) {
            this.circuit = circuit;
            this.parts = new BoardPart[circuit.height][circuit.width];
            this.owners = new ChipInstance[circuit.height][circuit.width];

            // Apply the built-in parts (positions were already validated by the circuit)
            circuit.builtInParts.forEach((pos, part) -> parts[pos.y][pos.x] = part);
        }

        /** Recalculates every upgrade from scratch using the predicates of all parts. */
        public void applyAllParts() {
            UpgradeBoost boost = new UpgradeBoost();

            for (int y = 0; y < parts.length; y++) {
                for (int x = 0; x < parts[y].length; x++) {
                    BoardPart part = parts[y][x];

                    if (part == null) continue;

                    UpgradeBoost.ModificationHolder modification = part.getPredicate().apply(x, y, this);

                    if (modification != null) boost.addModification(modification.upgrade(), modification);
                }
            }

            // Start clean, otherwise upgrades from a chip that was removed would stay in the map.
            // (Assumes calculate() fills the map it is given.)
            upgrades.clear();
            boost.calculate(upgrades);
        }

        /** Read-only view of the last calculated upgrades. */
        public Map<MachineUpgrade, Double> getUpgrades() {
            return Collections.unmodifiableMap(upgrades);
        }

        public @Nullable BoardPart getPartAt(int x, int y) {
            return withinSpace(x, y) ? parts[y][x] : null;
        }

        /** The chip instance that owns this cell, or null (empty cell, built-in part or outside the board). */
        public @Nullable ChipInstance getChipAt(int x, int y) {
            return withinSpace(x, y) ? owners[y][x] : null;
        }

        /** Read-only view of every chip currently on this board, in placement order. */
        public Set<ChipInstance> getChips() {
            return Collections.unmodifiableSet(chips);
        }

        /**
         * Checks, without changing anything, whether the chip would fit with its core on (x, y).
         * Use this for drag previews; {@link #tryPlaceChip} runs the same check before placing.
         */
        public boolean canPlaceChip(UpgradeChip chip, int x, int y) {
            return collectCells(chip, x, y) != null;
        }

        /**
         * Places a new instance of the chip so that its core lands on (x, y).
         * Nothing is changed unless every part of the chip fits.
         *
         * @return the new instance, or null if it is out of bounds or overlaps something
         */
        public @Nullable ChipInstance tryPlaceChip(UpgradeChip chip, int x, int y) {
            // 1. Validate everything first, without touching the board.
            List<PendingCell> pending = collectCells(chip, x, y);
            if (pending == null) return null;

            // 2. Apply: one fresh instance owns all of these cells.
            Vector2i core = chip.getCorePos();
            int originX = x - core.x;
            int originY = y - core.y;

            List<Vector2i> cells = new ArrayList<>(pending.size());
            for (PendingCell cell : pending) cells.add(new Vector2i(cell.x(), cell.y()));

            ChipInstance instance = new ChipInstance(chip, originX, originY, x, y, cells);

            for (PendingCell cell : pending) {
                parts[cell.y()][cell.x()] = cell.part();
                owners[cell.y()][cell.x()] = instance;
            }
            chips.add(instance);

            return instance;
        }

        /** The board cells the chip would fill, or null if it is out of bounds, overlaps something or has no parts. */
        private @Nullable List<PendingCell> collectCells(UpgradeChip chip, int x, int y) {
            Objects.requireNonNull(chip, "chip");

            if (!withinSpace(x, y)) return null;

            Vector2i core = chip.getCorePos();
            int originX = x - core.x;
            int originY = y - core.y;

            List<PendingCell> pending = new ArrayList<>();

            for (int chipY = 0; chipY < chip.getHeight(); chipY++) {
                for (int chipX = 0; chipX < chip.getWidth(); chipX++) {
                    UpgradeChip.ChipPart part = chip.getPartAt(chipX, chipY);

                    if (part == null) continue; // blank cell of the chip's shape

                    int boardX = originX + chipX;
                    int boardY = originY + chipY;

                    if (!withinSpace(boardX, boardY) || containsPartAt(boardX, boardY)) return null;

                    pending.add(new PendingCell(boardX, boardY, part));
                }
            }

            return pending.isEmpty() ? null : pending;   // a chip with no parts cannot be placed
        }

        /** Same as {@link #tryPlaceChip}, for callers that only need to know whether it worked. */
        public boolean placeChip(UpgradeChip chip, int x, int y) {
            return tryPlaceChip(chip, x, y) != null;
        }

        /**
         * Removes the whole chip that owns the cell (x, y). Any cell of the chip works, not just the core.
         * Only that chip's own cells are cleared, so neighbours and built-in parts are never touched.
         *
         * @return the removed instance, or null if no chip owns this cell
         */
        public @Nullable ChipInstance removeChipAt(int x, int y) {
            ChipInstance instance = getChipAt(x, y);
            if (instance == null) return null;

            removeInstance(instance);
            return instance;
        }

        public boolean removeChip(int x, int y) {
            return removeChipAt(x, y) != null;
        }

        /**
         * Removes one specific instance (compared by identity).
         *
         * @return false if this instance is not on this board (already removed, or from another board)
         */
        public boolean removeChip(ChipInstance instance) {
            Objects.requireNonNull(instance, "instance");
            if (!chips.contains(instance)) return false;

            removeInstance(instance);
            return true;
        }

        /**
         * Removes every chip from the board. Built-in parts stay.
         *
         * @return the instances that were removed, in placement order (empty if there were none)
         */
        public List<ChipInstance> clearChips() {
            List<ChipInstance> removed = new ArrayList<>(chips); // snapshot, because removal changes the set
            removed.forEach(this::removeInstance);
            return removed;
        }

        /**
         * Removes every instance of one chip type, however many were placed. Other chips and built-in parts stay.
         *
         * @return the instances that were removed, in placement order (empty if none matched)
         */
        public List<ChipInstance> clearChips(UpgradeChip chipType) {
            Objects.requireNonNull(chipType, "chipType");

            List<ChipInstance> removed = new ArrayList<>();
            for (ChipInstance instance : chips) {
                if (instance.getChip().equals(chipType)) removed.add(instance);
            }
            removed.forEach(this::removeInstance);   // removed after the loop, so the set is not modified while iterating
            return removed;
        }

        /** Clears only the cells owned by this instance. */
        private void removeInstance(ChipInstance instance) {
            for (Vector2i cell : instance.cells) {
                parts[cell.y][cell.x] = null;
                owners[cell.y][cell.x] = null;
            }
            chips.remove(instance);
        }

        private boolean withinSpace(int x, int y) {
            return !(x >= circuit.width || y >= circuit.height || x < 0 || y < 0);
        }

        private boolean containsPartAt(int x, int y) {
            return parts[y][x] != null;
        }

        public UpgradeCircuit getUpgradeCircuit() {
            return circuit;
        }

        /** A copy of the part grid, indexed [y][x]. Prefer {@link #getPartAt}. */
        @Deprecated
        public BoardPart[][] getAllParts() {
            BoardPart[][] copy = new BoardPart[parts.length][];
            for (int y = 0; y < parts.length; y++) copy[y] = parts[y].clone();
            return copy;
        }

        private record PendingCell(int x, int y, UpgradeChip.ChipPart part) {}

    }

    public static class CircuitPart extends BoardPart {

        private final String id;

        protected CircuitPart(String id, AdjacentPredicate predicate) {
            super(predicate);
            this.id = id;
        }

        @Override
        public String id() {
            return id;
        }

    }

}
