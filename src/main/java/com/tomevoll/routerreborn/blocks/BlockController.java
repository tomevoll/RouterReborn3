package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.gui.block.ISixSideInventory;
import com.tomevoll.routerreborn.iface.IStorageController;
import com.tomevoll.routerreborn.tileentity.TileEntityController;

import java.util.List;

import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;

public class BlockController extends Block {
	public static final DirectionProperty FACING		= BlockStateProperties.HORIZONTAL_FACING;

	public BlockController(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
	}
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}


	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hit) {
		final BlockEntity tile = world.getBlockEntity(pos);
		if (tile instanceof TileEntityController) {
			if (!world.isClientSide) {

				NetworkHooks.openGui((ServerPlayer) player, (MenuProvider) tile, buf -> {
					buf.writeBlockPos(tile.getPos());
					buf.writeInt(((TileEntityController) tile).getContainerSize());
				});

			}
			return InteractionResult.SUCCESS;
		}

		return super.use(state, world, pos, player, handIn, hit);
	}

	@Override
	public BlockEntity createTileEntity(BlockState state, BlockGetter world) {
		return new TileEntityController();
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		@SuppressWarnings("deprecation")
		final List<ItemStack> lst = super.getDrops(state, builder);

		lst.add(new ItemStack(this));

		return lst;

	}

	@Override
	public boolean hasTileEntity(BlockState state) {
		return true;
	}

	// blockstate changed, like a new block or removed block, or a state like a cable connection
	@Override
	public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {

		final BlockEntity	changed	= worldIn.getBlockEntity(fromPos);
		final BlockEntity	myTile	= worldIn.getBlockEntity(pos);
		if (myTile instanceof IStorageController)
			((IStorageController) myTile).TileNeighborChanged(fromPos, changed);
	}
}
