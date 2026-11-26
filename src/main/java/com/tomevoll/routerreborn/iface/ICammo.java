package com.tomevoll.routerreborn.iface;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface ICammo {
	@Nullable
	BlockState getCammo();

	boolean hasCammo();

	void setCammo(@Nullable BlockState state, int color);

	boolean shouldRender(Direction dir);

	boolean showCammo();
}
