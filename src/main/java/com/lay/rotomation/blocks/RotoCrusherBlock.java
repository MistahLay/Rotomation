package com.lay.rotomation.blocks;

import com.lay.rotomation.Rotomation;
import com.lay.rotomation.blocks.entities.RotoCrusherBlockEntity;
import com.lay.rotomation.blocks.helper.DirectionalBaseEntityBlock;
import com.lay.rotomation.registries.RotomationBlockEntities;
import com.lowdragmc.lowdraglib2.gui.factory.BlockUIMenuType;
import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.elements.*;
import com.lowdragmc.lowdraglib2.gui.ui.event.HoverTooltips;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.styletemplate.Sprites;
import com.lowdragmc.lowdraglib2.utils.XmlUtils;
import com.mojang.serialization.MapCodec;
import dev.vfyjxf.taffy.style.AlignItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.appliedenergistics.yoga.YogaFlexDirection;
import org.appliedenergistics.yoga.YogaJustify;
import org.jetbrains.annotations.Nullable;

public class RotoCrusherBlock extends DirectionalBaseEntityBlock<RotoCrusherBlockEntity> implements BlockUIMenuType.BlockUI {

    public static final MapCodec<RotoCrusherBlock> CODEC = simpleCodec(RotoCrusherBlock::new);
    public static final ResourceLocation XML_PATH = Rotomation.of("ldlib/rotocrusher_screen.xml");

    public RotoCrusherBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends DirectionalBaseEntityBlock<RotoCrusherBlockEntity>> codec() {
        return CODEC;
    }

    @Override
    public BlockEntityType<RotoCrusherBlockEntity> getBlockEntityType() {
        return RotomationBlockEntities.ROTOCRUSHER_BLOCK_ENTITY.get();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RotoCrusherBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            BlockUIMenuType.openUI((ServerPlayer) player, pos);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public ModularUI createUI(BlockUIMenuType.BlockUIHolder holder) {
        var xml = XmlUtils.loadXml(XML_PATH);
        if (xml == null) {
            throw new IllegalStateException("Could not load " + XML_PATH);
        }
        var ui = UI.of(xml);
        if (holder.player.level().getBlockEntity(holder.pos) instanceof RotoCrusherBlockEntity be) {
            var energy = be.getEnergyStorage(null);

            var bar = (ProgressBar) ui.select("#energy").findFirst().orElseThrow();
            var tipSource = new BindableValue<Component>();
            tipSource.bind(DataBindingBuilder.componentS2C(
                            () -> Component.literal(energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE"))
                    .remoteSetter(text -> bar.style(s -> s.tooltips(text.getString())))
                    .build());
            bar.addChild(tipSource);
            bar.bind(DataBindingBuilder.floatValS2C(
                    () -> energy.getEnergyStored() / (float) Math.max(1, energy.getMaxEnergyStored())
            ).build());
        }
        return ModularUI.of(
                ui, holder.player
        );
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

}
