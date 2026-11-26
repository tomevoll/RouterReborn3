package com.tomevoll.routerreborn.tileentity;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Block entity of a wall-lamp light block; tells its lamp when it is removed or a neighbour changes. */
public class TileEntityLightHor extends BlockEntity {
	private @Nullable TileEntityWallLamp owner = null;

	public TileEntityLightHor(BlockPos pos, BlockState state) {
		super(ModBlocks.TILE_LIGHT_HOR.get(), pos, state);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (this.owner != null)
			this.owner.removeLight(this.worldPosition);
	}

	public void setOwner(TileEntityWallLamp tile) {
		this.owner = tile;
		this.setChanged();
	}

	public void TileNeighborChanged(BlockPos fromPos, @Nullable BlockEntity changed) {
		if (this.owner != null)
			this.owner.addLights();
	}
}
