package com.lay.rotomation.api.upgrades;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages and lists of all the Machine Upgrades for an upgrade chip.
 * Prioritizes additions.
 */
public class UpgradeBoost {

    private final Map<MachineUpgrade, List<ModificationHolder>> modifications = new HashMap<>();

    protected UpgradeBoost() {}

    public void addModification(MachineUpgrade upgrade, ModificationHolder modification){
        if (modifications.containsKey(upgrade)) modifications.get(upgrade).add(modification);
        else {
            ArrayList<ModificationHolder> newModifications = new ArrayList<>();
            newModifications.add(modification);
            modifications.put(upgrade, newModifications);
        }
    }

    /**
     * Calculate all the modifications made by the boost
     */
    public Map<MachineUpgrade, Double> calculate(Map<MachineUpgrade, Double> defaults){
        for (Map.Entry<MachineUpgrade, List<ModificationHolder>> entry : modifications.entrySet()) {
            MachineUpgrade upgrade = entry.getKey();
            double calculated = addAll(entry.getValue(), defaults.containsKey(upgrade) ? defaults.get(upgrade) : upgrade.getDefaultValue());
            defaults.put(
                    upgrade,
                    calculated < 0 && !upgrade.allowNegative() ? 0 : calculated
            );
        }
        return defaults;
    }

    private static double addAll(List<ModificationHolder> modifications, double original){
        double modified = original;
        double multiplication = 1;
        double additiveMultiplication = 0;
        for (ModificationHolder modification : modifications) {
            if (modification.type == ModificationType.ADDITIVE || modification.type == ModificationType.SUBTRACTIVE) {
                modified = modification.apply(modified);
            } else if (modification.type == ModificationType.MULTIPLICATIVE) {
                multiplication = modification.apply(multiplication);
            } else {
                if (additiveMultiplication <= 0) additiveMultiplication = modification.b;
                else additiveMultiplication = modification.apply(additiveMultiplication);
            }
        }
        return ModificationType.ADDITIVE_MULTIPLICATIVE.apply(ModificationType.MULTIPLICATIVE.apply(modified, multiplication), additiveMultiplication);
    }

    public enum ModificationType{

        ADDITIVE,
        MULTIPLICATIVE,
        ADDITIVE_MULTIPLICATIVE,
        SUBTRACTIVE;

        public double apply(double a, double b) {
            switch (this) {
                case ADDITIVE -> {
                    return a + b;
                }
                case MULTIPLICATIVE -> {
                    return a * b;
                }
                case SUBTRACTIVE -> {
                    return a - b;
                }
                case ADDITIVE_MULTIPLICATIVE -> {
                    return a + (a * b);
                }
            };
            throw new RuntimeException("Unidentifiable Modification Type");
        }

        public ModificationHolder createHolder(MachineUpgrade upgrade, int b) {
            return new ModificationHolder(upgrade, this, b);
        }

    }

    public record ModificationHolder(MachineUpgrade upgrade, ModificationType type, double b){
        double apply(double a){ return type.apply(a, b); }
    }

}
