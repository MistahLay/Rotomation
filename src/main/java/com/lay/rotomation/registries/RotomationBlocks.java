package com.lay.rotomation.registries;

import com.lay.rotomation.Rotomation;
import com.lay.rotomation.blocks.FuelGeneratorBlock;
import com.lay.rotomation.blocks.RotoCrusherBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class RotomationBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Rotomation.MODID);

    public static final DeferredBlock<FuelGeneratorBlock> FUEL_GENERATOR_BLOCK = registerBlockItem("fuel_generator", () -> new FuelGeneratorBlock(
            BlockBehaviour.Properties.of()
                    .strength(3.5F)
    ));

    public static final DeferredBlock<RotoCrusherBlock> ROTOCRUSHER_BLOCK = registerBlockItem("rotocrusher", () -> new RotoCrusherBlock(
            BlockBehaviour.Properties.of()
                    .strength(3.5F)
    ));

    private static <T extends Block> DeferredBlock<T> registerBlockItem(String name, Supplier<T> block) {
        DeferredBlock<T> deferredBlock = BLOCKS.register(name, block);
        RotomationItems.ITEMS.registerSimpleBlockItem(name, deferredBlock);
        return deferredBlock;
    }

    private RotomationBlocks() { } // Never.

}
