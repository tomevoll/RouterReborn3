package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileHarvester;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Crop harvester. Properties come from {@link com.tomevoll.routerreborn.ModBlocks}. */
public class BlockHarvester extends AbstractBlockMachine {

	public BlockHarvester(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileHarvester(pos, state);
	}
}
