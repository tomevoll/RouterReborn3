package com.tomevoll.routerreborn.blocks;

import javax.annotation.Nullable;

import com.tomevoll.routerreborn.tileentity.TileEntityLightHor;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class BlockFluidLight extends LiquidBlock {
	public BlockFluidLight(Supplier<? extends FlowingFluid> supplier, Properties properties) {
		super(supplier, properties);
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
