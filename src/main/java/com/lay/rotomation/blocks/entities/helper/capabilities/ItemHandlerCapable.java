package com.lay.rotomation.blocks.entities.helper.capabilities;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.items.IItemHandler;

public interface ItemHandlerCapable {
    IItemHandler getItemHandler(Direction direction);
}
