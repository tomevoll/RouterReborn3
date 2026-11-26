package com.tomevoll.routerreborn.blocks;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.tileentity.TileEntityLightHor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;

/** Invisible light placed in front of a wall lamp. Properties (air, light 15) come from {@link com.tomevoll.routerreborn.ModBlocks}. */
public class BlockAirLightHor extends AirBlock implements EntityBlock {
	public BlockAirLightHor(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileEntityLightHor(pos, state);
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		// 26.x no longer passes the neighbour's position; the lamp only re-checks its light line anyway
		if (level.getBlockEntity(pos) instanceof TileEntityLightHor tile)
			tile.TileNeighborChanged(pos, null);
	}
}
