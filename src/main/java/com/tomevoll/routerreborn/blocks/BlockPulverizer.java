package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TilePulverizer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Electric pulverizer (restored from the 1.9 version). Properties come from {@link com.tomevoll.routerreborn.ModBlocks}. */
public class BlockPulverizer extends AbstractBlockMachine {

	public BlockPulverizer(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TilePulverizer(pos, state);
	}
}
