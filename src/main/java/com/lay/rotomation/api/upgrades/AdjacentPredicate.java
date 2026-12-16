package com.lay.rotomation.api.upgrades;

import org.jetbrains.annotations.Nullable;

public interface AdjacentPredicate {
    @Nullable UpgradeBoost.ModificationHolder apply(int x, int y, UpgradeCircuit.CircuitBoard board);

    static @Nullable UpgradeBoost.ModificationHolder emptyApply(int x, int y, UpgradeCircuit.CircuitBoard board) { return null; }
}
