package com.lay.rotomation.blocks.helper;

import com.lay.rotomation.blocks.entities.helper.SidedTickable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public abstract class ExtendedBaseEntityBlock<T extends BlockEntity> extends BaseEntityBlock {

    protected ExtendedBaseEntityBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable <H extends BlockEntity> BlockEntityTicker<H> getTicker(Level level, BlockState state, BlockEntityType<H> blockEntityType) {
        return createTickerHelper(
                blockEntityType,
                getBlockEntityType(),
                SidedTickable::tickBlockEntity
        );
    }

    public abstract BlockEntityType<T> getBlockEntityType();

    public T getCurrentBlockEntity(Level level, BlockPos pos){
        return (T) level.getBlockEntity(pos);
    }

}
