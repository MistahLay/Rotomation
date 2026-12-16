package com.lay.rotomation.screens;   // adjust to your package

import com.lay.rotomation.api.upgrades.MachineUpgrade;
import com.lay.rotomation.api.upgrades.UpgradeChip;
import com.lay.rotomation.api.upgrades.UpgradeCircuit;
import com.lay.rotomation.api.upgrades.managers.UpgradeChipManager;
import com.lowdragmc.lowdraglib2.gui.holder.ModularUIScreen;
import com.lowdragmc.lowdraglib2.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.utils.XmlUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Client-only screen for a CircuitBoard.
 * The palette lists every chip registered in UpgradeChipManager, and the boosts panel shows what the
 * board currently grants (CircuitBoard.getUpgrades()).
 * Left drag a chip from the palette onto the board: the hovered cell is the chip's core.
 * The palette is never consumed. Right click a placed chip to remove that whole chip.
 */
public final class UpgradeCircuitBoardScreen {

    private static final int CELL = 16;
    private static final ResourceLocation UI_FILE =
            ResourceLocation.fromNamespaceAndPath("rotomation", "ldlib/upgrade_chip_screen.xml");

    private static final int COLOR_EMPTY = 0x00000000;
    private static final int COLOR_BUILT_IN = 0xFF666666;
    private static final int COLOR_PREVIEW_OK = 0x8844FF44;
    private static final int COLOR_PREVIEW_BAD = 0x88FF4444;
    private static final int OUTLINE_COLOR = 0xFFADD8E6;

    private static final float HUE_STEP = 0.618034f;

    // edge bit flags
    private static final int TOP = 0, RIGHT = 1, BOTTOM = 2, LEFT = 3;

    private final UpgradeCircuit.CircuitBoard board;
    private final List<UpgradeChip> availableChips;
    private final int width;
    private final int height;

    private final UIElement[][] cells;
    private final UIElement[][] overlays;                       // fill colour + drag preview
    private final UIElement[][][] edges;                        // outline strips, created lazily
    private final int[][] shownFill;                            // caches, so only changed cells are restyled
    private final int[][] shownEdges;
    private final Map<UIElement, int[]> cellOf = new IdentityHashMap<>();        // any element inside a cell -> {x, y}
    private final Map<UpgradeChip, Integer> chipColors = new IdentityHashMap<>();

    private Label status;
    private UIElement boostsBox;
    private final List<Label> boostLabels = new ArrayList<>();   // pooled, reused on every refresh
    private UpgradeChip dragging;            // the palette chip being dragged (the palette itself is never modified)
    private int previewX = -1, previewY = -1;

    private UpgradeCircuitBoardScreen(UpgradeCircuit.CircuitBoard board) {
        this.board = board;
        this.availableChips = UpgradeChipManager.getAllChips();   // every registered chip, in registration order

        UpgradeCircuit circuit = board.getUpgradeCircuit();
        this.width = circuit.getWidth();
        this.height = circuit.getHeight();

        this.cells = new UIElement[height][width];
        this.overlays = new UIElement[height][width];
        this.edges = new UIElement[height][width][4];
        this.shownFill = new int[height][width];
        this.shownEdges = new int[height][width];
    }

    /** Opens a screen on a brand new empty board of this circuit. */
    public static void open(UpgradeCircuit circuit) {
        open(circuit.createBoard());
    }

    /** Opens a screen on an existing board (for example the one a machine already has). */
    public static void open(UpgradeCircuit.CircuitBoard board) {
        Minecraft.getInstance().setScreen(new ModularUIScreen(
                new UpgradeCircuitBoardScreen(board).build(),
                Component.literal("Upgrade Screen")));
    }

    // ---------------------------------------------------------------- build

    private ModularUI build() {
        var xml = XmlUtils.loadXml(UI_FILE);
        if (xml == null) throw new IllegalStateException("Could not load " + UI_FILE);
        var ui = UI.of(xml);

        UIElement grid = find(ui, "#grid");
        UIElement palette = find(ui, "#palette");
        UIElement clear = find(ui, "#clear");
        status = (Label) find(ui, "#status");
        boostsBox = find(ui, "#boosts");

        grid.lss("width", width * CELL);
        grid.lss("height", height * CELL);

        buildGrid(grid);
        buildPalette(palette);

        clear.addEventListener(UIEvents.CLICK, e -> {
            board.clearChips();
            status.setText("Cleared all chips");
            onBoardChanged();
        });

        onBoardChanged();
        return ModularUI.of(ui);
    }

    private static UIElement find(Object ui, String selector) {
        return ((UI) ui).select(selector).findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing element " + selector + " in " + UI_FILE));
    }

    private void buildGrid(UIElement grid) {
        for (int y = 0; y < height; y++) {
            var row = new UIElement().addClass("row");
            for (int x = 0; x < width; x++) {
                var cell = new UIElement().addClass("cell");          // chip_slot texture comes from the XML style
                var overlay = new UIElement().layout(l -> l.widthPercent(100).heightPercent(100));
                overlay.style(s -> s.background(new ColorRectTexture(COLOR_EMPTY)));
                cell.addChild(overlay);

                int[] pos = {x, y};
                cellOf.put(cell, pos);
                cellOf.put(overlay, pos);      // the mouse can hit any of these
                cells[y][x] = cell;
                overlays[y][x] = overlay;
                row.addChild(cell);
            }
            grid.addChild(row);
        }

        grid.addEventListener(UIEvents.DRAG_UPDATE, e -> {
            int[] pos = cellOf.get(e.target);
            if (pos == null || dragging == null) return;
            previewX = pos[0];
            previewY = pos[1];
            refresh();
        }, true);

        grid.addEventListener(UIEvents.DRAG_LEAVE, e -> clearPreview(), true);

        grid.addEventListener(UIEvents.DRAG_PERFORM, e -> {
            boolean changed = false;
            int[] pos = cellOf.get(e.target);
            if (pos != null && dragging != null) {
                var placed = board.tryPlaceChip(dragging, pos[0], pos[1]);
                status.setText(placed != null ? "Placed " + label(dragging) : "Can't place there");
                changed = placed != null;
            }
            dragging = null;
            previewX = -1;
            previewY = -1;
            if (changed) onBoardChanged(); else refresh();
        }, true);

        grid.addEventListener(UIEvents.MOUSE_DOWN, e -> {
            if (e.button != 1) return;
            int[] pos = cellOf.get(e.target);
            if (pos == null) return;

            var removed = board.removeChipAt(pos[0], pos[1]);
            if (removed != null) {
                status.setText("Removed " + label(removed.getChip()));
                onBoardChanged();
            } else if (board.getPartAt(pos[0], pos[1]) != null) {
                status.setText("That part is built in");
            } else {
                status.setText("Nothing to remove");
            }
        }, true);
    }

    private void buildPalette(UIElement palette) {
        for (UpgradeChip chip : availableChips) {
            var item = new UIElement().addClass("palette_item");
            Vector2i core = chip.getCorePos();
            int color = colorOf(chip);

            for (int y = 0; y < chip.getHeight(); y++) {
                var row = new UIElement().addClass("row");
                for (int x = 0; x < chip.getWidth(); x++) {
                    var swatch = new UIElement().addClass("swatch");
                    if (chip.getPartAt(x, y) != null) {
                        int swatchColor = (x == core.x && y == core.y) ? lighten(color) : color;
                        swatch.style(s -> s.background(new ColorRectTexture(swatchColor)));
                    }
                    row.addChild(swatch);
                }
                item.addChild(row);
            }

            item.addEventListener(UIEvents.MOUSE_DOWN, e -> {
                if (e.button != 0) return;
                dragging = chip;
                item.startDrag(chip, null);
            });
            item.addEventListener(UIEvents.DRAG_END, e -> {
                dragging = null;
                clearPreview();
            });

            palette.addChild(item);
        }
    }

    private int colorOf(UpgradeChip chip) {
        Integer color = chipColors.get(chip);
        if (color == null) {
            float hue = (chipColors.size() * HUE_STEP) % 1.0f;
            color = 0xFF000000 | Mth.hsvToRgb(hue, 0.55f, 0.95f);
            chipColors.put(chip, color);
        }
        return color;
    }

    private static int lighten(int argb) {
        int r = ((argb >> 16 & 0xFF) + 255) / 2;
        int g = ((argb >> 8 & 0xFF) + 255) / 2;
        int b = ((argb & 0xFF) + 255) / 2;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** The chip's registered id, e.g. "speed_chip". Swap for a translated name when you have lang keys. */
    private static String label(UpgradeChip chip) {
        return chip.getId();
    }

    /** Fill colour of a cell: the owning chip's colour, grey for a built-in part, otherwise empty. */
    private int fillColorAt(int x, int y) {
        var owner = board.getChipAt(x, y);
        if (owner != null) return colorOf(owner.getChip());
        return board.getPartAt(x, y) != null ? COLOR_BUILT_IN : COLOR_EMPTY;
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    /** Board cells the chip would cover if its core were on (coreX, coreY). May include cells outside the board. */
    private static List<int[]> footprint(UpgradeChip chip, int coreX, int coreY) {
        Vector2i core = chip.getCorePos();
        List<int[]> result = new ArrayList<>();
        for (int y = 0; y < chip.getHeight(); y++) {
            for (int x = 0; x < chip.getWidth(); x++) {
                if (chip.getPartAt(x, y) != null) {
                    result.add(new int[]{coreX - core.x + x, coreY - core.y + y});
                }
            }
        }
        return result;
    }

    /** One 1px strip along one side of a cell. Created the first time it is needed. */
    private UIElement edge(int x, int y, int side) {
        UIElement e = edges[y][x][side];
        if (e != null) return e;

        e = new UIElement();
        e.lss("position", "absolute");
        switch (side) {
            case TOP -> {
                e.lss("top", 0);
                e.lss("left", 0);
                e.lss("width", CELL);
                e.lss("height", 1);
            }
            case RIGHT -> {
                e.lss("top", 0);
                e.lss("right", 0);
                e.lss("width", 1);
                e.lss("height", CELL);
            }
            case BOTTOM -> {
                e.lss("bottom", 0);
                e.lss("left", 0);
                e.lss("width", CELL);
                e.lss("height", 1);
            }
            default -> {
                e.lss("top", 0);
                e.lss("left", 0);
                e.lss("width", 1);
                e.lss("height", CELL);
            }
        }
        e.style(s -> s.background(new ColorRectTexture(OUTLINE_COLOR)));
        cellOf.put(e, new int[]{x, y});     // so clicks that land on the outline still hit this cell
        cells[y][x].addChild(e);
        edges[y][x][side] = e;
        return e;
    }

    /** Sides of this cell that border another chip instance, an empty cell or the board edge. */
    private int edgeMask(int x, int y) {
        var owner = board.getChipAt(x, y);
        if (owner == null) return 0;       // built-in parts and empty cells get no outline

        int mask = 0;
        // compared by identity, so two chips of the same type still get separate outlines
        if (board.getChipAt(x, y - 1) != owner) mask |= 1 << TOP;
        if (board.getChipAt(x + 1, y) != owner) mask |= 1 << RIGHT;
        if (board.getChipAt(x, y + 1) != owner) mask |= 1 << BOTTOM;
        if (board.getChipAt(x - 1, y) != owner) mask |= 1 << LEFT;
        return mask;
    }


    private void onBoardChanged() {
        board.applyAllParts();
        refresh();
        refreshBoosts();
    }

    /** Lists every boost the board currently grants, one label per line. Labels are reused, never rebuilt. */
    private void refreshBoosts() {
        List<String> lines = new ArrayList<>();
        board.getUpgrades().forEach((upgrade, value) -> lines.add(upgradeName(upgrade) + ": " + formatBoost(value)));
        Collections.sort(lines);                    // the map is unordered, so sort to keep the list from jumping around
        if (lines.isEmpty()) lines.add("No boosts");

        for (int i = 0; i < lines.size(); i++) {
            if (i == boostLabels.size()) {
                Label created = new Label();
                boostLabels.add(created);
                boostsBox.addChild(created);
            }
            Label line = boostLabels.get(i);
            line.setText(lines.get(i));
            line.setDisplay(true);
        }
        for (int i = lines.size(); i < boostLabels.size(); i++) {
            boostLabels.get(i).setDisplay(false);   // surplus labels from an earlier, longer list
        }
    }

    /** MachineUpgrade has no display name in the code I saw, so this prettifies its toString (ENERGY_EFFICIENCY -> Energy efficiency). */
    private static String upgradeName(MachineUpgrade upgrade) {
        String text = String.valueOf(upgrade).toLowerCase(Locale.ROOT).replace('_', ' ');
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private static String formatBoost(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.format(Locale.ROOT, "%.2f", value);
    }

    private void clearPreview() {
        previewX = -1;
        previewY = -1;
        refresh();
    }

    /** Recomputes fill and outline of every cell, restyling only what changed. */
    private void refresh() {
        int[][] wanted = new int[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                wanted[y][x] = fillColorAt(x, y);
            }
        }

        if (dragging != null && previewX >= 0) {
            boolean ok = board.canPlaceChip(dragging, previewX, previewY);
            int color = ok ? COLOR_PREVIEW_OK : COLOR_PREVIEW_BAD;
            for (int[] cell : footprint(dragging, previewX, previewY)) {
                int x = cell[0];
                int y = cell[1];
                if (inBounds(x, y) && wanted[y][x] == COLOR_EMPTY) wanted[y][x] = color;
            }
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = wanted[y][x];
                if (color != shownFill[y][x]) {
                    shownFill[y][x] = color;
                    overlays[y][x].style(s -> s.background(new ColorRectTexture(color)));
                }

                int mask = edgeMask(x, y);
                int old = shownEdges[y][x];
                if (mask == old) continue;
                shownEdges[y][x] = mask;
                for (int side = 0; side < 4; side++) {
                    boolean want = (mask >> side & 1) != 0;
                    boolean had = (old >> side & 1) != 0;
                    if (want == had) continue;
                    if (want) {
                        edge(x, y, side).setDisplay(true);
                    } else if (edges[y][x][side] != null) {
                        edges[y][x][side].setDisplay(false);
                    }
                }
            }
        }
    }
}
