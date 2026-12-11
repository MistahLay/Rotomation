package com.lay.rotomation.blocks.entities;

import com.lay.rotomation.blocks.entities.helper.GeneratorBlockEntity;
import com.lay.rotomation.blocks.entities.helper.capabilities.ItemHandlerCapable;
import com.lay.rotomation.blocks.entities.helper.energy.EnergyGenerator;
import com.lay.rotomation.registries.RotomationBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class FuelGeneratorBlockEntity extends GeneratorBlockEntity implements ItemHandlerCapable {

    public static int ENERGY_MULTIPLIER = 1;
    public static String INVENTORY_ID = "inventory";

    private final ItemStackHandler inventory = new ItemStackHandler() {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot != 0 || stack.getBurnTime(RecipeType.SMELTING) > 0;
        }
    };

    private int ticks = 0;

    public FuelGeneratorBlockEntity(BlockPos pos, BlockState blockState) {
        super(RotomationBlockEntities.FUEL_GENERATOR_BLOCK_ENTITY.get(), pos, blockState, new EnergyGenerator(10000000));
    }

    @Override
    public void serverTick(Level level, BlockPos pos, BlockState state) {
        generator.extractTick(level, pos);
        if ((++ticks % 20) == 0) {
            ItemStack stack = inventory.getStackInSlot(0);
            if (stack.isEmpty()) return;
            int energy = stack.getBurnTime(RecipeType.SMELTING) * ENERGY_MULTIPLIER;
            if (generator.generateEnergy(energy)){
                stack.shrink(1);
            }
            setChanged();
        }
    }

    @Override
    public void clientTick(Level level, BlockPos pos, BlockState state) { }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(INVENTORY_ID, inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound(INVENTORY_ID));
    }

    @Override
    public IItemHandler getItemHandler(Direction direction) {
        return inventory;
    }
}
