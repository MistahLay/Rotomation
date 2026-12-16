package com.lay.rotomation.api.upgrades.managers;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.lay.rotomation.api.upgrades.UpgradeCircuit;
import org.jetbrains.annotations.Nullable;

public final class UpgradeCircuitManager {

    private static final BiMap<String, UpgradeCircuit> CIRCUITS = HashBiMap.create();

    public static final UpgradeCircuit ROTOCRUSHER_UPGRADE_CIRCUIT = register(
            UpgradeCircuit.Builder.create(14, 12, "rotocrusher").build()
    );

    private static UpgradeCircuit register(UpgradeCircuit circuit) {
        if (contains(circuit)) throw new IllegalArgumentException("Circuit " + circuit.getId() + " is already registered at " + UpgradeCircuitManager.class);
        CIRCUITS.put(circuit.getId(), circuit);
        return circuit;
    }

    public static @Nullable UpgradeCircuit getCircuit(String id) {
        return CIRCUITS.get(id);
    }

    public static boolean contains(String id){
        return CIRCUITS.containsKey(id);
    }

    public static boolean contains(UpgradeCircuit circuit) {
        return CIRCUITS.containsValue(circuit);
    }

}
