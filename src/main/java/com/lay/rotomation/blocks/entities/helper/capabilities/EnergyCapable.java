package com.lay.rotomation.blocks.entities.helper.capabilities;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.energy.IEnergyStorage;

public interface EnergyCapable {
    IEnergyStorage getEnergyStorage(Direction direction);
}
