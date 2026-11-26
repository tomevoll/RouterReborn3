package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileQuarry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Quarry. Properties come from {@link com.tomevoll.routerreborn.ModBlocks}. */
public class BlockQuarry extends AbstractBlockMachine {
	public static final VoxelShape FULL_AABB = Block.box(0D, 0D, 0D, 16D, 16D, 16D);

	public BlockQuarry(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return FULL_AABB;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileQuarry(pos, state);
	}
}
