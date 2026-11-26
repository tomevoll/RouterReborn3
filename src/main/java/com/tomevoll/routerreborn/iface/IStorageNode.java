package com.tomevoll.routerreborn.iface;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

public interface IStorageNode {
	void addController(IStorageController controller);

	int getItemCount();

	ItemStack getItemStack();

	ItemStack getItemType();

	void TileNeighborChanged(BlockPos fromPos, BlockEntity changed);
}
