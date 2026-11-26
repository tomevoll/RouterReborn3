package com.tomevoll.routerreborn.blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.tileentity.TileSpecialChest;

import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The special chest. Has the vanilla chest TYPE property and combiner helpers for the renderer, but is always placed
 * as SINGLE (as in the original mod).
 */
public class BlockChest extends AbstractGuiBlock {
	public static final EnumProperty<Direction>	FACING	= BlockStateProperties.HORIZONTAL_FACING;
	protected static final VoxelShape			model	= Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);
	public static final EnumProperty<ChestType>	TYPE	= BlockStateProperties.CHEST_TYPE;

	public static DoubleBlockCombiner.NeighborCombineResult<? extends TileSpecialChest> combine(BlockState state, Level world, BlockPos pos, boolean override) {
		final BiPredicate<LevelAccessor, BlockPos> blocked = override ? (w, p) -> false : ChestBlock::isChestBlockedAt;
		return DoubleBlockCombiner.combineWithNeigbour(ModBlocks.CHEST_TILE.get(), BlockChest::getBlockType, BlockChest::getConnectedDirection, FACING, state, world, pos, blocked);
	}

	public static DoubleBlockCombiner.BlockType getBlockType(BlockState state) {
		return switch (state.getValue(TYPE)) {
		case SINGLE -> DoubleBlockCombiner.BlockType.SINGLE;
		case RIGHT -> DoubleBlockCombiner.BlockType.FIRST;
		case LEFT -> DoubleBlockCombiner.BlockType.SECOND;
		};
	}

	public static Direction getConnectedDirection(BlockState state) {
		final Direction direction = state.getValue(FACING);
		return state.getValue(TYPE) == ChestType.LEFT ? direction.getClockWise() : direction.getCounterClockWise();
	}

	public static DoubleBlockCombiner.Combiner<TileSpecialChest, Float2FloatFunction> opennessCombiner(final LidBlockEntity lid) {
		return new DoubleBlockCombiner.Combiner<>() {
			@Override
			public Float2FloatFunction acceptNone() {
				return lid::getOpenNess;
			}

			@Override
			public Float2FloatFunction acceptSingle(TileSpecialChest single) {
				return single::getOpenNess;
			}

			@Override
			public Float2FloatFunction acceptDouble(TileSpecialChest first, TileSpecialChest second) {
				return angle -> Math.max(first.getOpenNess(angle), second.getOpenNess(angle));
			}
		};
	}

	public BlockChest(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TYPE, ChestType.SINGLE));
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileSpecialChest(pos, state);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, TYPE);
	}

	/** Drawn by the block entity renderer only. */
	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return model;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(TYPE, ChestType.SINGLE);
	}

	/** Lid open count arrives as block event 1. */
	@Override
	protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int b0, int b1) {
		super.triggerEvent(state, level, pos, b0, b1);
		final BlockEntity be = level.getBlockEntity(pos);
		return be != null && be.triggerEvent(b0, b1);
	}

	/** The old AbstractGuiBlock dropped the block itself (there are no loot tables). */
	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		final List<ItemStack> lst = new ArrayList<>(super.getDrops(state, builder));
		lst.add(new ItemStack(this));
		return lst;
	}
}
