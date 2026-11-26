package com.tomevoll.routerreborn.gui.block.modules;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A machine whose six faces can each be configured (world directions, not relative to the machine's facing).
 * Used by {@link ModuleSideConfig}.
 */
public interface ISideConfigTile {
	int	NONE	= 0;
	int	INPUT	= 1;
	int	OUTPUT	= 2;
	int	BOTH	= 3;
	int	MODES	= 4;

	int getSideMode(Direction side);

	void setSideMode(Direction side, int mode);

	/** Pull input from neighbouring inventories on input sides. */
	boolean getAutoInput();

	void setAutoInput(boolean value);

	/** Push output into neighbouring inventories on output sides. */
	boolean getAutoOutput();

	void setAutoOutput(boolean value);

	/** The block shown in the 3D side configuration view. */
	BlockState getConfigBlockState();

	static boolean allowsInput(int mode) {
		return mode == INPUT || mode == BOTH;
	}

	static boolean allowsOutput(int mode) {
		return mode == OUTPUT || mode == BOTH;
	}
}
