package com.tomevoll.routerreborn.util;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.Level;

public class InfoTile {
	public String		invName		= "";
	public boolean		isPassthrew	= false;
	public BlockPos		pos;
	public BlockEntity	tile;

	public InfoTile(BlockEntity tile, Level worldObj, BlockPos position, boolean isPassthrew) {
		this.tile = tile;
		this.invName = this.getTileName(tile, worldObj);
		this.worldPosition = position;
		this.isPassthrew = isPassthrew;
	}

	public String getTileName(BlockEntity tile, Level worldObj) {

		if (tile == null)
			return "NULL";

		final Block blc = tile.getBlockState().getBlock();
		// blc.getName();
		return blc.getDescriptionId();// .getRegistryName() .getPath().toString();// .getName().getString();
	}

	public MutableComponent getName(Block blc) {
		return new TranslatableComponent(blc.getDescriptionId());
	}
}
