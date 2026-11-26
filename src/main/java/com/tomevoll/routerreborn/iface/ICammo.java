package com.tomevoll.routerreborn.iface;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;

public interface ICammo {
	BlockState getCammo();

	boolean hasCammo();

	void setCammo(BlockState state, int color);

	boolean shouldRender(Direction dir);

	boolean showCammo();
}
