package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileHarvester;


import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.BlockGetter;

public class BlockHarvester extends AbstractBlockMachine {
	public BlockHarvester() {
		super();
		this.setRegistryName("harvester");
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	protected BlockEntity onCreateTileEntity(BlockState state, BlockGetter world) {
		return new TileHarvester();
	}
}
