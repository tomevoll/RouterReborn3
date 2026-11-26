package com.tomevoll.routerreborn.gui.block.modules;

import net.minecraft.core.Direction;

public interface IGuiRedstoneTile {
	int getRedstoneMode(Direction side);

	/** Called on both sides when the redstone tab is set up: add the modes with {@link ModuleRedstone#AddRedstoneMode}. */
	void RegisterRedstoneModes(ModuleRedstone module, Direction side);

	void setRedstoneMode(int mode, Direction side);
}
