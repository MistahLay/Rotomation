package com.lay.rotomation;

import com.lay.rotomation.blocks.entities.helper.capabilities.EnergyCapable;
import com.lay.rotomation.blocks.entities.helper.capabilities.ItemHandlerCapable;
import com.lay.rotomation.registries.RotomationBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.function.Supplier;

@EventBusSubscriber(modid = Rotomation.MODID)
public final class RotomationEvents {
    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {

        for (Supplier<? extends BlockEntityType<? extends BlockEntity>> supplier : RotomationBlockEntities.ITEM_HANDLER_CAPABLE) {
            event.registerBlockEntity(
                    Capabilities.ItemHandler.BLOCK,
                    supplier.get(),
                    (blockEntity, direction) -> blockEntity instanceof ItemHandlerCapable itemHandleable ? itemHandleable.getItemHandler(direction) : null
            );
        }

        for (Supplier<? extends BlockEntityType<? extends BlockEntity>> supplier : RotomationBlockEntities.ENERGY_CAPABLE) {
            event.registerBlockEntity(
                    Capabilities.EnergyStorage.BLOCK,
                    supplier.get(),
                    (blockEntity, direction) -> blockEntity instanceof EnergyCapable itemHandleable ? itemHandleable.getEnergyStorage(direction) : null
            );
        }

    }
}
