package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileItemConduit;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockItemConduit extends BlockConduit {
	public BlockItemConduit(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileItemConduit(pos, state);
	}
}
