package com.tomevoll.routerreborn.blocks;

import javax.annotation.Nullable;

import com.tomevoll.routerreborn.tileentity.TileEntityLightHor;

import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class BlockAirLightHor extends AirBlock {
	public BlockAirLightHor() {
		super(Properties.create(Material.AIR).lightLevel(blockState -> 15).doesNotBlockMovement().noDrops().setAirSupply());
		this.setRegistryName("airlighthor");
	}

	@Nullable
	@Override
	public BlockEntity createTileEntity(BlockState state, BlockGetter world) {
		return new TileEntityLightHor();
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {

		final BlockEntity	changed	= worldIn.getBlockEntity(fromPos);
		final BlockEntity	myTile	= worldIn.getBlockEntity(pos);
		if (myTile instanceof TileEntityLightHor)
			((TileEntityLightHor) myTile).TileNeighborChanged(fromPos, changed);
	}
}
