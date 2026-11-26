package com.tomevoll.routerreborn.tileentity;

import java.util.Stack;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.AbstractBlockMachine;
import com.tomevoll.routerreborn.blocks.BlockAirLightHor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Wall lamp: places invisible light blocks ({@link BlockAirLightHor}, or the light-emitting water
 * {@link com.tomevoll.routerreborn.blocks.BlockFluidLight} in water) up to 5 blocks in front of it.
 */
public class TileEntityWallLamp extends BlockEntity implements TickableTile {

	private boolean					isRemoving			= false;
	private int						updateLightTimer	= -1;
	private final Stack<BlockPos>	updateOwnerList		= new Stack<>();

	public TileEntityWallLamp(BlockPos pos, BlockState state) {
		super(ModBlocks.TILE_WALL_LAMP.get(), pos, state);
	}

	private @Nullable Direction getFacing() {
		final BlockState state = this.getBlockState();
		return state.hasProperty(AbstractBlockMachine.FACING) ? state.getValue(AbstractBlockMachine.FACING) : null;
	}

	void addLights() {
		if (this.isRemoving || this.level == null || this.level.isClientSide())
			return;

		final Direction facing = this.getFacing();
		if (facing == null)
			return;
		final BlockState	lightAir		= ModBlocks.BLOCK_LIGHT_HOR.get().defaultBlockState();
		final BlockState	lightWater		= ModBlocks.BLOCK_WATER.get().defaultBlockState();
		BlockPos			tpos			= this.getBlockPos();
		boolean				shouldSetLight	= true;

		for (int x = 0; x < 5; x++) {
			tpos = tpos.relative(facing);
			final BlockState lstate = this.level.getBlockState(tpos);
			if (this.level.isEmptyBlock(tpos)) {
				if (lstate.is(lightAir.getBlock())) {
					if (!shouldSetLight) {
						this.level.setBlock(tpos, Blocks.AIR.defaultBlockState(), 3);
						this.level.removeBlockEntity(tpos);
					}
				} else if (lstate.is(Blocks.AIR)) {
					if (shouldSetLight)
						this.level.setBlock(tpos, lightAir, 3);
					this.updateOwnerList.push(tpos.immutable());
				}
			} else if (lstate.is(Blocks.WATER)) {
				if (shouldSetLight)
					this.level.setBlock(tpos, lightWater, 3);
			} else if (lstate.is(lightWater.getBlock()) && !shouldSetLight)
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

	/** The lamp is being broken/replaced (not on chunk unload): take its lights with it. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		this.removeLights(state);
	}

	public void removeLight(BlockPos pos) {
		if (!this.isRemoving)
			this.updateLightTimer = 20;
	}

	private void removeLights(BlockState state) {
		if (this.level == null || this.level.isClientSide() || !state.hasProperty(AbstractBlockMachine.FACING))
			return;
		this.isRemoving = true;
		final Direction	facing	= state.getValue(AbstractBlockMachine.FACING);
		BlockPos		tpos	= this.getBlockPos();

		for (int x = 0; x < 5; x++) {
			tpos = tpos.relative(facing);
			final BlockState lstate = this.level.getBlockState(tpos);
			if (this.level.isEmptyBlock(tpos)) {
				if (lstate.getBlock() instanceof BlockAirLightHor) {
					this.level.setBlock(tpos, Blocks.AIR.defaultBlockState(), 3);
					this.level.removeBlockEntity(tpos);
				}
			} else if (lstate.is(ModBlocks.BLOCK_WATER.get()))
				this.level.setBlock(tpos, Blocks.WATER.defaultBlockState(), 3);
		}
	}

	@Override
	public void tick() {
		if (this.level == null)
			return;
		if (this.updateLightTimer > 0)
			this.updateLightTimer--;

		if (this.updateLightTimer == 0) {
			this.addLights();
			this.updateLightTimer = -1;
		}

		if (!this.updateOwnerList.isEmpty()) {
			final BlockPos n = this.updateOwnerList.pop();
			if (this.level.getBlockEntity(n) instanceof TileEntityLightHor t)
				t.setOwner(this);
		}
	}

	public void TileNeighborChanged(BlockPos fromPos, @Nullable BlockEntity changed) {
		this.addLights();
	}
}
