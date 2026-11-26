package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

public class TileEntityLightHor extends BlockEntity {
	TileEntityWallLamp owner = null;

	public TileEntityLightHor() {
		super(ModBlocks.TILE_LIGHT_HOR);
	}

	@Override
	public void remove() {

		if (this.owner != null)
			this.owner.removeLight(this.worldPosition);
		super.remove();
	}

	public void setOwner(TileEntityWallLamp tile) {
		this.owner = tile;
		this.setChanged();
	}

	public void TileNeighborChanged(BlockPos fromPos, BlockEntity changed) {
		if (this.owner != null)
			this.owner.addLights();
	}
}
