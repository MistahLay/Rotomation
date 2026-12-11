package com.lay.rotomation.blocks.entities.helper.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Builtin auto output and energy generation helper.
 */
public class EnergyGenerator extends MutableEnergyStorage {

    public EnergyGenerator(int capacity) {
        super(capacity);
    }

    public boolean generateEnergy(int generatedEnergy, boolean overflow){
        if (energy >= capacity) {
            return overflow;
        }
        energy = Math.min(energy+=generatedEnergy, capacity);
        return true;
    }

    public boolean generateEnergy(int generatedEnergy){
        return generateEnergy(generatedEnergy, false);
    }

    /**
     * Pushes energy to adjacent sources automatically
     */
    public void extractTick(Level level, BlockPos pos){
        for (Direction dir : Direction.values()) {
            IEnergyStorage source = level.getCapability(
                    Capabilities.EnergyStorage.BLOCK,
                    pos.relative(dir),
                    dir.getOpposite());

            if (source == null) continue;

            int transferableEnergy = Math.min(energy, maxExtract);
            if (transferableEnergy <= 0) return;

            int potentialTransfer = source.receiveEnergy(transferableEnergy, true);
            if (potentialTransfer <= 0) continue;

            energy-=potentialTransfer;
            source.receiveEnergy(transferableEnergy, false);
        }
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        return 0;
    }

    @Override
    public boolean canReceive() { return false; }
}
