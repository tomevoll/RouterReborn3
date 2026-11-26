package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileEntityWallLamp;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;

public class BlockWallLamp extends AbstractBlockMachine {
	public static final VoxelShape		EAST		= Block.box(0, 3.2, 3.2, .5, 12.8, 12.8);
	public static final VoxelShape		NORTH		= Block.box(3.2, 3.2, 15.5, 12.8, 12.8, 16);
	public static final VoxelShape		SOUTH		= Block.box(3.2, 3.2, 0, 12.8, 12.8, .5);
	public static final BooleanProperty	WATERLOGGED	= BlockStateProperties.WATERLOGGED;
	public static final VoxelShape		WEST		= Block.box(15.5, 3.2, 3.2, 16, 12.8, 12.8);

	public BlockWallLamp(Properties properties) {
		super(properties.lightLevel(blockState -> 15));
		this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(WATERLOGGED);
	}

	@SuppressWarnings("deprecation")
	@Override
	public FluidState getFluidState(BlockState state) {
		return state.get(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@SuppressWarnings("deprecation")
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {

		switch (state.get(FACING)) {
		case NORTH:
			return NORTH;
		case SOUTH:
			return SOUTH;
		case EAST:
			return EAST;
		case WEST:
			return WEST;
		default:
			return super.getShape(state, worldIn, pos, context);

		}

		// return Block.box(3.2, 3.2, 0, 12.8, 12.8, .5);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		context.getFace();
		final BlockPos		blockpos	= context.getPos();
		final FluidState	fluidstate	= context.getLevel().getFluidState(blockpos);
		if (fluidstate.getType() == Fluids.WATER)
			state = state.setValue(WATERLOGGED, true);
		else
			state = state.setValue(WATERLOGGED, false);
		return state;
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
		final Direction		direction	= state.get(FACING);
		final BlockPos		blockpos	= pos.relative(direction.getOpposite());
		final BlockState	blockstate	= worldIn.getBlockState(blockpos);
		return blockstate.isFaceSturdy(worldIn, blockpos, direction);
	}

	// blockstate changed, like a new block or removed block, or a state like a cable connection
	@Override
	public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {

		final BlockEntity	changed	= worldIn.getBlockEntity(fromPos);
		final BlockEntity	myTile	= worldIn.getBlockEntity(pos);
		if (myTile instanceof TileEntityWallLamp)
			((TileEntityWallLamp) myTile).TileNeighborChanged(fromPos, changed);
	}

	@Override
	protected BlockEntity onCreateTileEntity(BlockState state, BlockGetter world) {
		return new TileEntityWallLamp();
	}

	@SuppressWarnings("deprecation")
	@Override
	public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
		if (stateIn.get(WATERLOGGED))
			worldIn.getLiquidTicks().scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
		return super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
	}

}
