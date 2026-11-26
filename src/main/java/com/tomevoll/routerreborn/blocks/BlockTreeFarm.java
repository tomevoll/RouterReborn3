package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileTreeFarm;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.BlockGetter;

public class BlockTreeFarm extends AbstractBlockMachine {
	public BlockTreeFarm() {
		super();
		this.setRegistryName("treefarm");
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	protected BlockEntity onCreateTileEntity(BlockState state, BlockGetter world) {
		return new TileTreeFarm();
	}
}
