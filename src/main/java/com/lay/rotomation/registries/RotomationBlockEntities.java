package com.lay.rotomation.registries;

import com.lay.rotomation.Rotomation;
import com.lay.rotomation.blocks.entities.FuelGeneratorBlockEntity;
import com.lay.rotomation.blocks.entities.RotoCrusherBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Array;
import java.util.*;
import java.util.function.Supplier;

public final class RotomationBlockEntities {

    public static final List<Supplier<? extends BlockEntityType<?>>> ENERGY_CAPABLE = new ArrayList<>();
    public static final List<Supplier<? extends BlockEntityType<?>>> ITEM_HANDLER_CAPABLE = new ArrayList<>();
    public static final List<Supplier<? extends BlockEntityType<?>>> FLUID_HANDLER_CAPABLE = new ArrayList<>();

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Rotomation.MODID);

    public static final Supplier<BlockEntityType<FuelGeneratorBlockEntity>> FUEL_GENERATOR_BLOCK_ENTITY = registerBlockEntity(
            "fuel_generator_block_entity",
            () -> BlockEntityType.Builder.of(
                    FuelGeneratorBlockEntity::new,
                    RotomationBlocks.FUEL_GENERATOR_BLOCK.get()
            ).build(null), ENERGY_CAPABLE, ITEM_HANDLER_CAPABLE
    );

    public static final Supplier<BlockEntityType<RotoCrusherBlockEntity>> ROTOCRUSHER_BLOCK_ENTITY = registerBlockEntity(
            "rotocrusher_block_entity",
            () ->  BlockEntityType.Builder.of(
                    RotoCrusherBlockEntity::new,
                    RotomationBlocks.ROTOCRUSHER_BLOCK.get()
            ).build(null), ENERGY_CAPABLE, ITEM_HANDLER_CAPABLE
    );

    private static <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(String name, Supplier<BlockEntityType<T>> supplier) {
        return BLOCK_ENTITY_TYPES.register(name + "_block_entity", supplier);
    }

    private static <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(String name, Supplier<BlockEntityType<T>> supplier, List<Supplier<? extends BlockEntityType<?>>>... capabilities) {
        Supplier<BlockEntityType<T>> registeredBlockEntity = registerBlockEntity(name, supplier);
        for (List<Supplier<? extends BlockEntityType<?>>> capabilityList : capabilities) {
            capabilityList.add(registeredBlockEntity);
        }
        return registeredBlockEntity;
    }

    private RotomationBlockEntities() { } // Nope.

}

