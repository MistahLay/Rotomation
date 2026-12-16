package com.lay.rotomation.blocks.entities.helper;

import com.lay.rotomation.blocks.entities.helper.capabilities.EnergyCapable;
import com.lay.rotomation.blocks.entities.helper.energy.MutableEnergyStorage;
import com.lay.rotomation.items.UpgradeChipItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class MachineBlockEntity extends BlockEntity implements SidedTickable, EnergyCapable {

    protected final MutableEnergyStorage energyStorage;

    public MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, MutableEnergyStorage energyStorage) {
        super(type, pos, blockState);
        this.energyStorage = energyStorage;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.deserializeNBT(registries, tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        energyStorage.serializeNBT(registries, tag);
    }

    @Override
    public @Nullable MutableEnergyStorage getEnergyStorage(Direction direction) {
        return energyStorage;
    }

    abstract public List<UpgradeChipItem> getSupportedUpgrades();

}
