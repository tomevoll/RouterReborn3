package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileGenerator;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Fuel generator. Properties come from {@link com.tomevoll.routerreborn.ModBlocks}. */
public class BlockGenerator extends AbstractBlockMachine {

	public BlockGenerator(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileGenerator(pos, state);
	}
}
