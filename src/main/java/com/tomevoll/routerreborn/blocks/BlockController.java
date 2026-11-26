package com.tomevoll.routerreborn.blocks;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.iface.IStorageController;
import com.tomevoll.routerreborn.tileentity.TileEntityController;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.phys.BlockHitResult;

public class BlockController extends Block implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

	public BlockController(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileEntityController(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? null : (lvl, pos, st, be) -> {
			if (be instanceof TileEntityController c)
				c.tick();
		};
	}

	/** Opens the storage terminal; ContainerGridBase.fromNetwork reads the position and the slot count. */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof TileEntityController tile))
			return InteractionResult.PASS;
		if (player instanceof ServerPlayer sp)
			sp.openMenu(tile, buf -> {
				buf.writeBlockPos(tile.getBlockPos());
				buf.writeInt(tile.getContainerSize());
			});
		return InteractionResult.SUCCESS;
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		final List<ItemStack> lst = new ArrayList<>(super.getDrops(state, builder));
		lst.add(new ItemStack(this));
		return lst;
	}

	/** No fromPos in 26.x: offer every neighbour to the controller (known nodes are cheap no-ops). */
	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
		if (level.getBlockEntity(pos) instanceof IStorageController controller)
			for (final Direction d : Direction.values()) {
				final BlockPos n = pos.relative(d);
				controller.TileNeighborChanged(n, level.getBlockEntity(n));
			}
	}
}
