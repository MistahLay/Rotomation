package com.lay.rotomation.blocks.entities.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public interface SidedTickable {

    void serverTick(Level level, BlockPos pos, BlockState state);
    void clientTick(Level level, BlockPos pos, BlockState state);

    static void tickBlockEntity(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity){
        if (blockEntity instanceof SidedTickable tickable) {
            if (level.isClientSide) tickable.clientTick(level, pos, state);
            else tickable.serverTick(level, pos, state);
        }
    }
}
