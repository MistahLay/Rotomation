package com.lay.rotomation.blocks;

import com.lay.rotomation.blocks.entities.FuelGeneratorBlockEntity;
import com.lay.rotomation.blocks.helper.DirectionalBaseEntityBlock;
import com.lay.rotomation.registries.RotomationBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

public class FuelGeneratorBlock extends DirectionalBaseEntityBlock<FuelGeneratorBlockEntity> {
    public static final MapCodec<FuelGeneratorBlock> CODEC = simpleCodec(FuelGeneratorBlock::new);

    public FuelGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<FuelGeneratorBlockEntity> getBlockEntityType() {
        return RotomationBlockEntities.FUEL_GENERATOR_BLOCK_ENTITY.get();
    }

    @Override
    protected MapCodec<? extends DirectionalBaseEntityBlock<FuelGeneratorBlockEntity>> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FuelGeneratorBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.getBurnTime(RecipeType.SMELTING) > 0) {
            if (!level.isClientSide) {
                IItemHandler inventory = getCurrentBlockEntity(level, pos).getItemHandler(null);
                ItemStack newStack = inventory.insertItem(0, stack, false);
                player.setItemInHand(hand, newStack);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
