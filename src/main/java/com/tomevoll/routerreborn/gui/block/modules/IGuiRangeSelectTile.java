package com.tomevoll.routerreborn.gui.block.modules;

import net.minecraft.core.Direction;

public interface IGuiRangeSelectTile {
	boolean getDestroyFluid();

	int getMaxRange();

	int getOffsetY();

	int getRange(Direction facing);

	boolean getShowRange();

	void resetYLevel();

	void setDestroyFluid(boolean b);

	void setOffsetY(int val);

	void setRange(Direction facing, int range);

	void setShowRange(boolean val);
}
