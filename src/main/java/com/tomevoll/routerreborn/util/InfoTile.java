package com.tomevoll.routerreborn.util;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** A block entity found by a scanner, with its block's translation key (used by the machine filter). */
public class InfoTile {
	public String		invName		= "";
	public boolean		isPassthrew	= false;
	public BlockPos		pos;
	public BlockEntity	tile;

	public InfoTile(BlockEntity tile, @Nullable Level level, BlockPos position, boolean isPassthrew) {
		this.tile = tile;
		this.invName = this.getTileName(tile, level);
		this.pos = position;
		this.isPassthrew = isPassthrew;
	}

	public String getTileName(@Nullable BlockEntity tile, @Nullable Level level) {
		if (tile == null)
			return "NULL";
		return tile.getBlockState().getBlock().getDescriptionId();
	}

	public MutableComponent getName(Block blc) {
		return Component.translatable(blc.getDescriptionId());
	}
}
