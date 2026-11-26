package com.tomevoll.routerreborn.iface;

import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface IConnector {
	int getConnectionType(boolean ignoreForced);

	boolean getForced();

	int getRedstoneMode();

	void readFromNBT(CompoundTag tagCompound);

	void setConnectionType(TileConduit conduit, int type);

	void setForced(TileConduit conduit, boolean forced);

	void setRedstoneMode(int mode);

	// public BlockEntity getTile();
	void setTile(BlockEntity tile);

	CompoundTag save(CompoundTag tag);
}
