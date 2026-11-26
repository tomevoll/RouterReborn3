package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileTreeFarm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Tree farm. Properties come from {@link com.tomevoll.routerreborn.ModBlocks}. */
public class BlockTreeFarm extends AbstractBlockMachine {

	public BlockTreeFarm(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileTreeFarm(pos, state);
	}
}
