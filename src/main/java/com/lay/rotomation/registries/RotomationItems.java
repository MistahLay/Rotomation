package com.lay.rotomation.registries;

import com.lay.rotomation.Rotomation;
import com.lay.rotomation.items.UpgradeChipItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RotomationItems {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Rotomation.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ROTOMATION_TAB = CREATIVE_MODE_TABS.register("rotomation_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.rotomation"))
            .icon(() -> new ItemStack(RotomationBlocks.FUEL_GENERATOR_BLOCK.asItem()))
            .displayItems((parameters, output) -> {
                RotomationItems.ITEMS.getEntries().forEach(itemHolder -> output.accept(itemHolder.get()));
            }).build());

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Rotomation.MODID);

    // General upgrade chips
    public static final DeferredItem<UpgradeChipItem> SPEED_CHIP = registerUpgradeChip("speed"); // Faster processing speeds
    public static final DeferredItem<UpgradeChipItem> ENERGY_CHIP = registerUpgradeChip("energy"); // Increased energy storage
    public static final DeferredItem<UpgradeChipItem> EFFICIENCY_CHIP = registerUpgradeChip("efficiency"); // Decrease in energy consumption

    // Somewhat common upgrade chips
    public static final DeferredItem<UpgradeChipItem> SLOT_CHIP = registerUpgradeChip("slot"); // Increased slot capacity of the machine

    // Specific chip upgrades
    public static final DeferredItem<UpgradeChipItem> ROTOM_CHIP = registerUpgradeChip("rotom"); // Enables an extra rotom in the rotom controller
    public static final DeferredItem<UpgradeChipItem> LENGTH_CHIP = registerUpgradeChip("area"); // Increases the length of a specific feature, numerical value

    private static DeferredItem<UpgradeChipItem> registerUpgradeChip(String chipName) {
        return ITEMS.register(chipName + "_chip", () -> new UpgradeChipItem(new Item.Properties().stacksTo(16)));
    }

    private RotomationItems() { } // No Creating

}
