package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileFurnace;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Electric furnace. Properties come from {@link com.tomevoll.routerreborn.ModBlocks}. */
public class BlockFurnace extends AbstractBlockMachine {

	public BlockFurnace(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileFurnace(pos, state);
	}
}
