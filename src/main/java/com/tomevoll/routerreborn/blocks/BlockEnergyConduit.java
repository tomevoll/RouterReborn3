package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileEnergyConduit;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEnergyConduit extends BlockConduit {
	public BlockEnergyConduit(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileEnergyConduit(pos, state);
	}
}
