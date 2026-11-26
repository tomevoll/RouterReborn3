package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.AbstractBlockMachine;
import com.tomevoll.routerreborn.blocks.BlockAirLightHor;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

public class TileEntityWallLamp extends BlockEntity implements TickableTile {

	boolean			isRemoving			= false;

	List<BlockPos>	lights				= new ArrayList<>();

	int				updateLightTimer	= -1;

	Stack<BlockPos>	updateOwnerList		= new Stack<>();

	public TileEntityWallLamp() {
		super(ModBlocks.TILE_WALL_LAMP);
	}

	void addLights() {
		if (this.isRemoving)
			return;
		if (this.level.isClientSide)
			return;

		final BlockState	state			= this.getBlockState();
		final Direction		facing			= state.get(AbstractBlockMachine.FACING);
		BlockPos			tpos			= this.getBlockPos();
		boolean				shouldSetLight	= true;

		for (int x = 0; x < 5; x++) {
			tpos = tpos.add(facing.getNormal());
			final BlockState lstate = this.level.getBlockState(tpos);
			if (this.level.isEmptyBlock(tpos)) {

				if (lstate.getBlock().equals(ModBlocks.BLOCK_LIGHT_HOR.getBlock())) {
					if (!shouldSetLight) {
						this.level.setBlock(tpos, Blocks.AIR.defaultBlockState(), 3);
						this.level.removeBlockEntity(tpos);
					}
				} else if (lstate.getBlock().equals(Blocks.AIR.getBlock())) {
					if (shouldSetLight)
						this.level.setBlock(tpos, ModBlocks.BLOCK_LIGHT_HOR.defaultBlockState(), 3);
					this.updateOwnerList.pushPose(tpos.immutable());
				}
			} else if (lstate.getBlock().equals(Blocks.WATER.getBlock())) {
				if (shouldSetLight)
					this.level.setBlock(tpos, ModBlocks.BLOCK_WATER.defaultBlockState(), 3);
			} else if (lstate.getBlock().equals(ModBlocks.BLOCK_WATER.getBlock()) && !shouldSetLight)
				this.level.setBlock(tpos, Blocks.WATER.defaultBlockState(), 3);
			else
				shouldSetLight = false;
		}
	}

	@Override
	public void onLoad() {
		super.onLoad();
		this.updateLightTimer = 5;
		this.isRemoving = false;
	}

	@Override
	public void remove() {
		this.removeLights();
		super.remove();

	}

	public void removeLight(BlockPos pos) {
		if (!this.isRemoving)
			this.updateLightTimer = 20;
	}

	void removeLights() {
		if (this.level.isClientSide)
			return;
		this.isRemoving = true;
		final BlockState	state	= this.getBlockState();
		final Direction		facing	= state.get(AbstractBlockMachine.FACING);
		BlockPos			tpos	= this.getBlockPos();

		for (int x = 0; x < 5; x++) {
			tpos = tpos.add(facing.getNormal());
			final BlockState lstate = this.level.getBlockState(tpos);
			if (this.level.isEmptyBlock(tpos)) {

				if (lstate.getBlock() instanceof BlockAirLightHor) {
					this.level.setBlock(tpos, Blocks.AIR.defaultBlockState(), 3);
					this.level.removeBlockEntity(tpos);
				}
			} else if (lstate.getBlock().equals(ModBlocks.BLOCK_WATER.getBlock()))
				this.level.setBlock(tpos, Blocks.WATER.defaultBlockState(), 3);
		}

	}

	@Override
	public void tick() {
		if (this.updateLightTimer > 0)
			this.updateLightTimer--;

		if (this.updateLightTimer == 0) {
			this.addLights();
			this.updateLightTimer = -1;
		}

		if (!this.updateOwnerList.isEmpty()) {
			final BlockPos		n	= this.updateOwnerList.popPose();
			final BlockEntity	t	= this.level.getBlockEntity(n);
			if (t != null && t instanceof TileEntityLightHor)
				((TileEntityLightHor) t).setOwner(this);
		}

	}

	public void TileNeighborChanged(BlockPos fromPos, BlockEntity changed) {
		this.addLights();
	}
}