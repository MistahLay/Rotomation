package com.lay.rotomation.blocks.entities.helper.energy;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.energy.EnergyStorage;

public class MutableEnergyStorage extends EnergyStorage {

    public static String ENERGY_ID = "energy";

    public MutableEnergyStorage(int capacity) {
        super(capacity);
    }

    public void setCapacity(int capacity){
        this.capacity = capacity;
    }

    public void setMaxReceive(int maxReceive){
        this.maxReceive = maxReceive;
    }

    public void setMaxExtract(int maxExtract){
        this.maxExtract = maxExtract;
    }

    public Tag serializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        return tag.put(ENERGY_ID, serializeNBT(provider));
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        Tag energyTag = tag.get(MutableEnergyStorage.ENERGY_ID);
        if (energyTag != null) deserializeNBT(provider, energyTag);
    }

}
