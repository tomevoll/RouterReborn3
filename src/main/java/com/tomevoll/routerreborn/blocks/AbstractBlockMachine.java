package com.tomevoll.routerreborn.blocks;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.core.Direction;

/** Horizontal-facing machine with a RUNNING (lit) state. Properties come from {@link com.tomevoll.routerreborn.ModBlocks}. */
public abstract class AbstractBlockMachine extends AbstractGuiBlock {
	public static final EnumProperty<Direction>	FACING	= BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty			RUNNING	= BlockStateProperties.LIT;

	public AbstractBlockMachine(Properties prop) {
		super(prop);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(RUNNING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, RUNNING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(RUNNING, false);
	}
}
