package com.lay.rotomation.blocks.entities.helper;

import com.lay.rotomation.blocks.entities.helper.capabilities.EnergyCapable;
import com.lay.rotomation.blocks.entities.helper.energy.EnergyGenerator;
import com.lay.rotomation.blocks.entities.helper.energy.MutableEnergyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public abstract class GeneratorBlockEntity extends BlockEntity implements SidedTickable, EnergyCapable {

    protected final EnergyGenerator generator;

    protected GeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, EnergyGenerator generator) {
        super(type, pos, blockState);
        this.generator = generator;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.generator.deserializeNBT(registries, tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.generator.serializeNBT(registries, tag);
    }

    @Override
    public @Nullable IEnergyStorage getEnergyStorage(Direction direction) {
        return generator;
    }

}
