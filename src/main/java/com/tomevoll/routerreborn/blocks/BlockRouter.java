package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileEntityRouter;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockRouter extends AbstractGuiBlock {

	// (old boxes had min/max swapped, which 26.x rejects)
	protected static final VoxelShape	CORE_AABB	= Block.box(0.2D, 0.2D, 0.2D, 15.8D, 15.8D, 15.8D);
	protected static final VoxelShape	CORE2_AABB	= Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);
	protected static final VoxelShape	CORE3_AABB	= Block.box(1.0D, 2.0D, 1.0D, 15.0D, 14.0D, 15.0D);
	protected static final VoxelShape	ROUTER		= Shapes.or(Shapes.or(CORE_AABB, CORE2_AABB), CORE3_AABB);

	public BlockRouter(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileEntityRouter(pos, state);
	}

	@Override
	protected int getLightDampening(BlockState state) {
		return 0;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return CORE_AABB;
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return false;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}
}
