package com.tomevoll.routerreborn.blocks;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.blocks.property.Tier;
import com.tomevoll.routerreborn.iface.IStorageNode;
import com.tomevoll.routerreborn.items.ItemWrench;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockBarrel extends Block implements EntityBlock {

	protected static final VoxelShape			CORE_AABB	= Block.box(0.2D, 0.2D, 0.2D, 15.8D, 15.8D, 15.8D);
	public static final EnumProperty<Direction>	FACING		= BlockStateProperties.HORIZONTAL_FACING;
	public static final Tier					TIER		= new Tier("tier");

	private final int							tier;

	public BlockBarrel(int tier, Properties properties) {
		super(properties);
		this.tier = tier;
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TIER, this.tier));
	}

	public int getTier() {
		return this.tier;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileEntityBarrel(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return (lvl, pos, st, be) -> {
			if (be instanceof TileEntityBarrel b)
				b.tick();
		};
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, TIER);
	}

	@Override
	protected int getLightDampening(BlockState state) {
		return 0;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return CORE_AABB;
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(TIER, this.tier);
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
		if (level.getBlockEntity(pos) instanceof IStorageNode node)
			for (final Direction d : Direction.values()) {
				final BlockPos n = pos.relative(d);
				node.TileNeighborChanged(n, level.getBlockEntity(n));
			}
	}

	// ---- interaction -----------------------------------------------------------------------------------------

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return this.activate(state, level, pos, player, hand);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		return this.activate(state, level, pos, player, InteractionHand.MAIN_HAND);
	}

	private static boolean isBarrelItem(ItemStack stack) {
		return Block.byItem(stack.getItem()) instanceof BlockBarrel;
	}

	/**
	 * Right click logic (also called by {@link com.tomevoll.routerreborn.items.BarrelBlockItem} for the sneak-upgrade).
	 * Returns CONSUME when the barrel was upgraded with the held barrel item. World changes happen server side only.
	 */
	public InteractionResult activate(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
		final ItemStack held = player.getItemInHand(hand);
		final boolean sneaking = player.isShiftKeyDown();

		if (sneaking && !held.isEmpty() && !(held.getItem() instanceof ItemWrench) && !isBarrelItem(held))
			return InteractionResult.PASS;

		if (!(level.getBlockEntity(pos) instanceof TileEntityBarrel tile))
			return InteractionResult.PASS;

		// debug fill, kept from the original
		if (!sneaking && held.getItem() instanceof ItemWrench
				&& (player.getName().getString().equalsIgnoreCase("tomevoll") || player.getName().getString().equalsIgnoreCase("dev"))) {
			if (!level.isClientSide()) {
				final int max = tile.slot.getMaxStackSize();
				tile.itemCount = state.getValue(TIER) == 1 ? 64 * max : state.getValue(TIER) == 2 ? 1024 * max : 4096 * max;
				tile.setChanged();
			}
			return InteractionResult.FAIL;
		}

		if (sneaking && held.isEmpty()) {
			if (!level.isClientSide())
				tile.lockUnlock(player, hand);
			return InteractionResult.SUCCESS;
		}

		if (sneaking && held.getItem() instanceof ItemWrench) {
			if (!level.isClientSide()) {
				Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), tile.createDropStack());
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
			}
			return InteractionResult.SUCCESS;
		}

		if (sneaking && isBarrelItem(held)) {
			final int curTier = state.getValue(TIER);
			final Block newBlock = Block.byItem(held.getItem());
			final int newTier = newBlock.defaultBlockState().getValue(TIER);
			if (held.getCount() > 1 || held.has(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA) || newTier <= curTier)
				return InteractionResult.FAIL;
			if (!level.isClientSide()) {
				final ItemStack slot = tile.slot;
				final int count = tile.itemCount;
				final boolean locked = tile.locked;
				final BlockState newState = newBlock.defaultBlockState().setValue(TIER, newTier).setValue(FACING, state.getValue(FACING));
				level.setBlock(pos, newState, 3);
				if (level.getBlockEntity(pos) instanceof TileEntityBarrel nt) {
					nt.tier = newTier;
					nt.copyContentsFrom(slot, count, locked);
				}
			}
			return InteractionResult.CONSUME;
		}

		if (!level.isClientSide())
			tile.blockActivated(player, hand);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TileEntityBarrel tile)
			tile.blockClicked(player);
	}

	// ---- drops: the barrel keeps its contents ------------------------------------------------------------------

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		final BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
		return List.of(be instanceof TileEntityBarrel tile ? tile.createDropStack() : new ItemStack(this));
	}

	/** Creative mode has no drops; like shulker boxes, drop a filled/locked barrel anyway (the old mod always did). */
	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && player.isCreative() && level.getBlockEntity(pos) instanceof TileEntityBarrel tile && (tile.locked || tile.itemCount > 0))
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, tile.createDropStack());
		return super.playerWillDestroy(level, pos, state, player);
	}
}
