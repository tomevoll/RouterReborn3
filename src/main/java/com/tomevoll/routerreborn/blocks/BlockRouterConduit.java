package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileRouterConduit;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockRouterConduit extends BlockConduit {
	public BlockRouterConduit(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileRouterConduit(pos, state);
	}
}
