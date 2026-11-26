package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.blocks.property.Tier;
import com.tomevoll.routerreborn.iface.IStorageNode;
import com.tomevoll.routerreborn.items.ItemWrench;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;

import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Containers;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext.Builder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class BlockBarrel extends Block {

	protected static final VoxelShape		CORE_AABB	= Block.box(15.8D, 15.8D, 15.8D, 0.2D, 0.2D, 0.2D);
	public static final DirectionProperty	FACING		= BlockStateProperties.HORIZONTAL_FACING;
	public static final Tier				TIER		= new Tier("tier");

	private static boolean never(BlockState state, BlockGetter reader, BlockPos pos) {
		return true;
	}

	private int tier = 1;

	public BlockBarrel(int i, Properties properties) {
		super(properties.notSolid().isViewBlocking(BlockBarrel::never).isRedstoneConductor(BlockBarrel::never));
		this.tier = i;
		this.registerDefaultState(this.defaultBlockState().setValue(TIER, this.tier));
	}

	@Override
	public BlockEntity createTileEntity(BlockState state, BlockGetter world) {
		return new TileEntityBarrel(this.tier);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, TIER);
	}

	@SuppressWarnings("deprecation")
	@Override
	public List<ItemStack> getDrops(BlockState state, Builder builder) {
		return super.getDrops(state, builder);
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 0; // worldIn.getMaxLightLevel();
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
		return CORE_AABB;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {

		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(TIER, this.tier);
	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	// blockstate changed, like a new block or removed block, or a state like a cable connection
	@Override
	public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {

		final BlockEntity	changed	= worldIn.getBlockEntity(fromPos);
		final BlockEntity	myTile	= worldIn.getBlockEntity(pos);
		if (myTile instanceof IStorageNode)
			((IStorageNode) myTile).TileNeighborChanged(fromPos, changed);
	}

	@SuppressWarnings("deprecation")
	@Override
	public InteractionResult use(BlockState state, Level worldIn, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hit) {

		if (player.isShiftKeyDown() && !player.getItemInHand(handIn).isEmpty() && !(player.getItemInHand(handIn).getItem() instanceof ItemWrench) && !(getBlockFromItem(player.getItemInHand(handIn).getItem()) instanceof BlockBarrel))
			return super.use(state, worldIn, pos, player, handIn, hit);

		if (!player.isShiftKeyDown() && (player.getItemInHand(handIn).getItem() instanceof ItemWrench) && (player.getName().getString().equalsIgnoreCase("tomevoll") || player.getName().getString().equalsIgnoreCase("dev"))) {
			final int				tier	= state.get(TIER);
			final TileEntityBarrel	tile	= (TileEntityBarrel) worldIn.getBlockEntity(pos);
			tile.itemCount = tier == 1 ? 64 * tile.slot.getMaxStackSize() : tier == 2 ? 1024 * tile.slot.getMaxStackSize() : 4096 * tile.slot.getMaxStackSize();
			tile.setChanged();
			return InteractionResult.FAIL;
		}

		// if(worldIn.isClientSide)
		// {

		if (player.isShiftKeyDown() && (getBlockFromItem(player.getItemInHand(handIn).getItem()) instanceof BlockBarrel)) {
			if (player.getItemInHand(handIn).getTagElement("BlockEntityTag") != null)
				return InteractionResult.FAIL;

			final int	tier		= state.get(TIER);
			final Block	itemState	= byItem(player.getItemInHand(handIn).getItem()).getBlock();
			final int	newTier		= itemState.defaultBlockState().get(TIER);

			if (newTier <= tier)
				return InteractionResult.FAIL;
		}

		// return InteractionResult.SUCCESS;

		// }

		BlockEntity tile = worldIn.getBlockEntity(pos);
		if (tile instanceof TileEntityBarrel)
			if (player.isShiftKeyDown() && player.getItemInHand(handIn).isEmpty())
				((TileEntityBarrel) tile).lockUnlock(player, handIn);
			else if (player.isShiftKeyDown() && player.getItemInHand(handIn).getItem() instanceof ItemWrench) {
				final ItemStack	toDrop	= new ItemStack(this);
				CompoundTag		tag		= new CompoundTag();
				tag = tile.write(tag);

				if (((TileEntityBarrel) tile).locked || ((TileEntityBarrel) tile).itemCount > 0) {
					toDrop.setTag(new CompoundTag());
					toDrop.addTagElement("BlockEntityTag", tag);
				}
				final NonNullList<ItemStack> lst = NonNullList.create();
				lst.add(toDrop);
				Containers.dropContents(worldIn, pos, lst);
				worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

			} else if (player.isShiftKeyDown() && (getBlockFromItem(player.getItemInHand(handIn).getItem()) instanceof BlockBarrel)) {
				if (player.getItemInHand(handIn).getCount() > 1)
					return InteractionResult.FAIL;

				final int	tier		= state.get(TIER);
				final Block	itemState	= byItem(player.getItemInHand(handIn).getItem()).getBlock();
				final int	newTier		= itemState.defaultBlockState().get(TIER);

				if (player.getItemInHand(handIn).getTagElement("BlockEntityTag") != null)
					return InteractionResult.FAIL;

				if (newTier <= tier)
					return InteractionResult.FAIL;

				if (newTier > tier) {
					((TileEntityBarrel) tile).tier = newTier;
					CompoundTag tag = new CompoundTag();
					tag = ((TileEntityBarrel) tile).write(tag);

					final BlockState newState = itemState.defaultBlockState().setValue(TIER, newTier).setValue(FACING, state.get(FACING));

					worldIn.setBlock(pos, newState, 3);
					tile = worldIn.getBlockEntity(pos);
					tile.read(newState, tag);
					return InteractionResult.CONSUME;
				} else
					((TileEntityBarrel) tile).blockActivated(player, handIn);

			} else
				((TileEntityBarrel) tile).blockActivated(player, handIn);

		return InteractionResult.SUCCESS;
	}

	@Override
	public void attack(BlockState state, Level worldIn, BlockPos pos, Player player) {
		if (worldIn.isClientSide)
			return;
		final BlockEntity tile = worldIn.getBlockEntity(pos);
		if (tile instanceof TileEntityBarrel)
			((TileEntityBarrel) tile).blockClicked(player);

	}

	@Override
	public void playerWillDestroy(Level worldIn, BlockPos pos, BlockState state, Player player) {

		if (!worldIn.isClientSide) {
			final ItemStack					toDrop	= new ItemStack(this);
			final NonNullList<ItemStack>	lst		= NonNullList.create();
			final TileEntityBarrel			t		= (TileEntityBarrel) worldIn.getBlockEntity(pos);

			if (t.locked || t.itemCount > 0) {
				CompoundTag tag = new CompoundTag();
				tag = t.write(tag);

				toDrop.setTag(new CompoundTag());
				toDrop.addTagElement("BlockEntityTag", tag);
			}

			lst.add(toDrop);
			Containers.dropContents(worldIn, pos, lst);
			worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

			// lst.add(toDrop);
			// Containers.dropContents(worldIn, pos, lst);
			// worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
		}
		super.playerWillDestroy(worldIn, pos, state, player);
	}

	@SuppressWarnings("deprecation")
	@Override
	public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {

		if ((state.getBlock().equals(newState.getBlock())))
			return;

		super.onRemove(state, worldIn, pos, newState, isMoving);
	}

}
