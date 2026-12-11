package com.lay.rotomation.blocks.entities;

import com.lay.rotomation.blocks.entities.helper.MachineBlockEntity;
import com.lay.rotomation.blocks.entities.helper.capabilities.ItemHandlerCapable;
import com.lay.rotomation.blocks.entities.helper.energy.MutableEnergyStorage;
import com.lay.rotomation.registries.RotomationBlockEntities;
import com.lowdragmc.lowdraglib2.gui.factory.BlockUIMenuType;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.styletemplate.Sprites;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RotoCrusherBlockEntity extends MachineBlockEntity implements ItemHandlerCapable {

    public static int MAX_LENGTH = 4;
    public static int MAX_WIDTH = 4;

    private static final Map<Item, Item> CRUSHING_RECIPE = new HashMap<>(); // TEMPORARY, ADD CUSTOM RECIPES
    {
        CRUSHING_RECIPE.put(Items.COBBLESTONE, Items.GRAVEL);
        CRUSHING_RECIPE.put(Items.GRAVEL, Items.DIRT);
        CRUSHING_RECIPE.put(Items.DIRT, Items.SAND);
        CRUSHING_RECIPE.put(Items.SAND, Items.REDSTONE);

        CRUSHING_RECIPE.put(Items.COAL, Items.DIAMOND);
    }

    private final RotoCrusherInventory inventory = new RotoCrusherInventory();

    public RotoCrusherBlockEntity(BlockPos pos, BlockState blockState) {
        super(RotomationBlockEntities.ROTOCRUSHER_BLOCK_ENTITY.get(), pos, blockState, new MutableEnergyStorage(200000));
    }

    @Override
    public void serverTick(Level level, BlockPos pos, BlockState state) {

    }

    @Override
    public void clientTick(Level level, BlockPos pos, BlockState state) { }

    @Override
    public IItemHandler getItemHandler(Direction direction) {
        return inventory;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        inventory.serializeNBT(registries);
        super.saveAdditional(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        inventory.deserializeNBT(registries, tag);
        super.loadAdditional(tag, registries);
    }

    public enum OutputDirection {
        NONE(0, 0),
        TOP(0, 1),
        BOTTOM(0, -1),
        LEFT(-1, 0),
        RIGHT(1, 0);

        public final int x;
        public final int y;

        OutputDirection(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public enum IOSlotMode {
        LAST_INPUT(0), // It's INPUT but it's the last priority
        INPUT(1),
        OUTPUT(2);

        public final int id;

        IOSlotMode(int id) {
            this.id = id;
        }
    }

    public record SlotConfiguration(OutputDirection outputDirection, IOSlotMode slotMode) { }

    public class RotoCrusherInventory extends ItemStackHandler {

        private final NonNullList<SlotConfiguration> slotModes;

        public RotoCrusherInventory() {
            super(MAX_LENGTH * MAX_WIDTH);
            slotModes = NonNullList.withSize(MAX_LENGTH * MAX_WIDTH, new SlotConfiguration(OutputDirection.NONE, IOSlotMode.INPUT));
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }

    }

}
