package com.lay.rotomation;

import com.lay.rotomation.api.upgrades.managers.UpgradeCircuitManager;
import com.lay.rotomation.screens.UpgradeCircuitBoardScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Rotomation.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Rotomation.MODID, value = Dist.CLIENT)
public class RotomationClient {
    public RotomationClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        
    }

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("blockblast").executes(ctx -> {
                    // defer by a tick, see the note below
                    Minecraft.getInstance().tell(() -> UpgradeCircuitBoardScreen.open(UpgradeCircuitManager.ROTOCRUSHER_UPGRADE_CIRCUIT));
                    return 1;
                })
        );
    }
}
