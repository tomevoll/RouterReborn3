package com.tomevoll.routerreborn.iface;

import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public interface IConnector {
	int getConnectionType(boolean ignoreForced);

	boolean getForced();

	int getRedstoneMode();

	/** Replaces the old readFromNBT(CompoundNBT). */
	void load(ValueInput in);

	/** Replaces the old writeToNBT(CompoundNBT). */
	void save(ValueOutput out);

	void setConnectionType(TileConduit conduit, int type);

	void setForced(TileConduit conduit, boolean forced);

	void setRedstoneMode(int mode);
}
