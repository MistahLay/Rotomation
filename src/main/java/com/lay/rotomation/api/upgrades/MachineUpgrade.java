package com.lay.rotomation.api.upgrades;

public enum MachineUpgrade {

    SPEED("speed", 1, false),
    ENERGY_EFFICIENCY("efficiency", 1, false),
    ENERGY_STORAGE("energy", 1, false);

    private final String id;
    private final double defaultVal;
    private final boolean negative;

    MachineUpgrade(String id, double defaultVal, boolean negative) {
        this.id = id;
        this.defaultVal = defaultVal;
        this.negative = negative;
    }

    public String getId() {
        return id;
    }

    public double getDefaultValue(){
        return defaultVal;
    }

    public boolean allowNegative(){
        return negative;
    }
}
