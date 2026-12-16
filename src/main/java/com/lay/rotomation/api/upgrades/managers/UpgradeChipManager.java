package com.lay.rotomation.api.upgrades.managers;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.lay.rotomation.api.upgrades.BoardPart;
import com.lay.rotomation.api.upgrades.MachineUpgrade;
import com.lay.rotomation.api.upgrades.UpgradeBoost;
import com.lay.rotomation.api.upgrades.UpgradeChip;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// For Registration and management of chips
public final class UpgradeChipManager {

    private static final BiMap<String, UpgradeChip> CHIPS = HashBiMap.create();
    private static final List<UpgradeChip> ORDERED = new ArrayList<>();   // registration order, for palettes and lists

    // These two fields must stay above the chips below: the chips register themselves while this class initialises.

    public static final UpgradeChip SPEED_CHIP = register(UpgradeChip.Builder.create(
            "speed_chip",
            "OX",
            "XX"
    ).build());

    public static final UpgradeChip ENERGY_CHIP = register(UpgradeChip.Builder.create(
            "energy_chip",
            "OXX",
            "XXX"
    ).build());

    public static final UpgradeChip ENERGY_EFFICIENCY_CHIP = register(UpgradeChip.Builder.create(
            "energy_efficiency_chip",
            "A ",
            "A ",
            "XO"
    ).addPredicate('A', (x, y, board) -> {
        BoardPart part = board.getPartAt(x + 1, y);
        if (part instanceof UpgradeChip.ChipPart chipPart) {
            return chipPart.getParentChip() == SPEED_CHIP ? UpgradeBoost.ModificationType.ADDITIVE.createHolder(MachineUpgrade.ENERGY_EFFICIENCY, 10) : null;
        }
        return null;
    }).build());

    private UpgradeChipManager() {}

    private static UpgradeChip register(UpgradeChip chip) {
        if (contains(chip.getId()) || contains(chip)) {
            throw new IllegalArgumentException("Chip " + chip.getId() + " is already registered at " + UpgradeChipManager.class);
        }

        CHIPS.put(chip.getId(), chip);
        ORDERED.add(chip);

        return chip;
    }

    public static @Nullable UpgradeChip getChip(String id) {
        return CHIPS.get(id);
    }

    /** Every registered chip, in registration order. The list is read-only. */
    public static List<UpgradeChip> getAllChips() {
        return Collections.unmodifiableList(ORDERED);
    }

    public static boolean contains(String id) {
        return CHIPS.containsKey(id);
    }

    public static boolean contains(UpgradeChip chip) {
        return CHIPS.containsValue(chip);
    }

}
