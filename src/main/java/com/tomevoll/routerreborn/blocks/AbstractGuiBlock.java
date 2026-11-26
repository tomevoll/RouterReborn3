package com.tomevoll.routerreborn.blocks;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.ISixSideInventory;
import com.tomevoll.routerreborn.gui.framework.ModularMenu;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Base for blocks whose block entity is an {@link AbstractGuiTile}: right-click opens the modular GUI (sneak-click
 * opens the side GUI for {@link ISixSideInventory} tiles), block entities implementing {@link TickableTile} are ticked,
 * and neighbour changes are forwarded to the tile.
 */
public abstract class AbstractGuiBlock extends Block implements EntityBlock {

	public AbstractGuiBlock(Properties properties) {
		super(properties);
	}

	@Override
	public abstract @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state);

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return (lvl, pos, st, be) -> {
			if (be instanceof TickableTile t)
				t.tick();
		};
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		final BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof AbstractGuiTile tile))
			return InteractionResult.PASS;
		if (!tile.hasGuiOnSide(hit.getDirection().ordinal()))
			return InteractionResult.FAIL;
		if (player instanceof ServerPlayer sp) {
			final Direction side = tile instanceof ISixSideInventory && player.isShiftKeyDown() ? hit.getDirection() : null;
			ModularMenu.open(sp, tile, side);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
		if (level.getBlockEntity(pos) instanceof AbstractGuiTile tile)
			for (final Direction d : Direction.values()) {
				final BlockPos n = pos.relative(d);
				tile.TileNeighborChanged(n, level.getBlockEntity(n));
			}
	}
}
