package com.lay.rotomation.blocks.entities.helper.capabilities;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public interface FluidHandlerCapable {
    IFluidHandler getFluidStorage(Direction direction);
}
