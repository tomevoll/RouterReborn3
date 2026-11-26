package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.tileentity.TileSpecialChest;

import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import java.util.function.BiPredicate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.Containers;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockChest<E extends BlockEntity> extends AbstractGuiBlock {
	public static final DirectionProperty		FACING	= BlockStateProperties.HORIZONTAL_FACING;
	protected static final VoxelShape			model	= Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);
	public static final EnumProperty<ChestType>	TYPE	= BlockStateProperties.CHEST_TYPE;

	@OnlyIn(Dist.CLIENT)
	public static DoubleBlockCombiner.ICallbackWrapper<? extends TileSpecialChest> combine(BlockState state, Level world, BlockPos pos, boolean override) {
		BiPredicate<LevelAccessor, BlockPos> bipredicate;
		if (override)
			bipredicate = (worldIn, posIn) -> {
				return false;
			};
		else
			bipredicate = ChestBlock::isChestBlockedAt;

		return DoubleBlockCombiner.combineWithNeigbour(ModBlocks.CHEST_TILE, BlockChest::getBlockType, BlockChest::getConnectedDirection, FACING, state, world, pos, bipredicate);
	}

	public static DoubleBlockCombiner.Type getBlockType(BlockState state) {
		return DoubleBlockCombiner.Type.SINGLE;
	}

	public static Direction getConnectedDirection(BlockState state) {
		final Direction direction = state.get(FACING);
		return state.get(TYPE) == ChestType.LEFT ? direction.getClockWise() : direction.getCounterClockWise();
	}

	@OnlyIn(Dist.CLIENT)
	public static DoubleBlockCombiner.ICallback<TileSpecialChest, Float2FloatFunction> opennessCombiner(final LidBlockEntity lid) {
		return new DoubleBlockCombiner.ICallback<TileSpecialChest, Float2FloatFunction>() {
			@Override
			public Float2FloatFunction acceptNone() {
				return lid::getOpenNess;
			}

			@Override
			public Float2FloatFunction acceptSingle(TileSpecialChest p_225538_1_) {
				return p_225538_1_::getOpenNess;
			}

			@Override
			public Float2FloatFunction acceptDouble(TileSpecialChest p_225539_1_, TileSpecialChest p_225539_2_) {
				return (angle) -> {
					return Math.max(p_225539_1_.getOpenNess(angle), p_225539_2_.getOpenNess(angle));
				};
			}
		};
	}

	public BlockChest() {
		super(Properties.create(Material.DIRT).sound(SoundType.METAL).strength(2.0f));
		this.setRegistryName("specialchest");
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TYPE, ChestType.SINGLE));
	}

	@Override
	public BlockEntity createTileEntity(BlockState state, BlockGetter world) {
		return new TileSpecialChest();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, TYPE);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
		return model;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		final ChestType	chesttype	= ChestType.SINGLE;
		final Direction	direction	= context.getHorizontalDirection().getOpposite();
		return this.defaultBlockState().setValue(FACING, direction).setValue(TYPE, chesttype);
	}

	@OnlyIn(Dist.CLIENT)
	public boolean hasCustomBreakingProgress(BlockState state) {
		return true;
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
		if (state.getBlock() != newState.getBlock()) {
			final BlockEntity tileentity = worldIn.getBlockEntity(pos);
			if (tileentity instanceof TileSpecialChest) {
				Containers.dropContents(worldIn, pos, (TileSpecialChest) tileentity);
				//
				// ((TileSpecialChest) tileentity).dropExtraItems();
				worldIn.updateNeighbourForOutputSignal(pos, this);
			}
		}
		// call this so the tileentity get removed
		super.onRemove(state, worldIn, pos, newState, isMoving);
	}

}
