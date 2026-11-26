package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileQuarry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;

public class BlockQuarry extends AbstractBlockMachine {
	public static final VoxelShape FULL_AABB = Block.box(0D, 0D, 0D, 16D, 16D, 16D);

	public BlockQuarry() {
		super();

		this.setRegistryName("quarry");
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
		return FULL_AABB;
	}

	@Override
	protected BlockEntity onCreateTileEntity(BlockState state, BlockGetter world) {
		return new TileQuarry();
	}

}
