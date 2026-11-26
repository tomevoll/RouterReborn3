package com.tomevoll.routerreborn.gui.block.modules;

import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IGuiRedstoneTile {
	int getRedstoneMode(Direction side);

	@OnlyIn(Dist.CLIENT)
	void RegisterRedstoneModes(ModuleRedstoneClient handler, Direction side);

	void setRedstoneMode(int mode, Direction side);
}
