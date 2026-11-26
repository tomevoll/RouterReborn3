package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileGenerator;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.BlockGetter;

public class BlockGenerator extends AbstractBlockMachine {

	public BlockGenerator() {
		super();
		this.setRegistryName("generator");

	}

	@Override
	protected BlockEntity onCreateTileEntity(BlockState state, BlockGetter world) {
		return new TileGenerator();
	}

}
