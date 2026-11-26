package com.tomevoll.routerreborn.iface;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

public interface IStorageController {
	void addCableNode(BlockPos position);

	void addStorageNode(BlockPos pos);

	void TileNeighborChanged(BlockPos fromPos, BlockEntity changed);

	void unloadCableNode(BlockPos pos);

	void unloadStorageNode(BlockPos pos);
}
