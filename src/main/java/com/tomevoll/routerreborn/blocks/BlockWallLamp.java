package com.tomevoll.routerreborn.blocks;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.tileentity.TileEntityWallLamp;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Waterloggable wall lamp; its block entity lights up the 5 blocks in front of it. Properties come from ModBlocks. */
public class BlockWallLamp extends AbstractBlockMachine {
	public static final VoxelShape		EAST		= Block.box(0, 3.2, 3.2, .5, 12.8, 12.8);
	public static final VoxelShape		NORTH		= Block.box(3.2, 3.2, 15.5, 12.8, 12.8, 16);
	public static final VoxelShape		SOUTH		= Block.box(3.2, 3.2, 0, 12.8, 12.8, .5);
	public static final BooleanProperty	WATERLOGGED	= BlockStateProperties.WATERLOGGED;
	public static final VoxelShape		WEST		= Block.box(15.5, 3.2, 3.2, 16, 12.8, 12.8);

	public BlockWallLamp(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(WATERLOGGED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(WATERLOGGED);
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
		case NORTH -> NORTH;
		case SOUTH -> SOUTH;
		case EAST -> EAST;
		case WEST -> WEST;
		default -> super.getShape(state, level, pos, context);
		};
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		final BlockState state = super.getStateForPlacement(context);
		return state.setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		final Direction	direction	= state.getValue(FACING);
		final BlockPos	blockpos	= pos.relative(direction.getOpposite());
		return level.getBlockState(blockpos).isFaceSturdy(level, blockpos, direction);
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		// 26.x no longer passes the neighbour's position; the lamp only re-checks its light line anyway
		if (level.getBlockEntity(pos) instanceof TileEntityWallLamp tile)
			tile.TileNeighborChanged(pos, null);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileEntityWallLamp(pos, state);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState,
			RandomSource random) {
		if (state.getValue(WATERLOGGED))
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}
}
