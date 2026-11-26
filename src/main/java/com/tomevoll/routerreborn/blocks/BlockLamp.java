package com.tomevoll.routerreborn.blocks;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;

/**
 * Ceiling lamp: fills the air below it with invisible {@link BlockLight} blocks; a redstone signal turns it off.
 * Properties come from {@link ModBlocks}.
 */
public class BlockLamp extends Block {

	public BlockLamp(Properties properties) {
		super(properties);
	}

	@Override
	public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction side) {
		return true;
	}

	@Override
	protected boolean isSignalSource(BlockState state) {
		return false;
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		final List<ItemStack> lst = new ArrayList<>(super.getDrops(state, params));
		lst.add(new ItemStack(this));
		return lst;
	}

	@Override
	public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
		return level.getBlockState(pos.below()).getBlock() instanceof BlockLight ? 15 : 0;
	}

	/** Light on: place the light column below; powered: remove it. */
	private void updateLight(Level level, BlockPos pos) {
		final BlockPos		below		= pos.below();
		final BlockState	downState	= level.getBlockState(below);
		if (level.getDirectSignalTo(pos) > 0) {
			if (downState.getBlock() instanceof BlockLight) {
				level.removeBlock(below, false);
				level.getLightEngine().checkBlock(below);
			}
		} else if (downState.isAir()) {
			level.setBlock(below, ModBlocks.LIGHT_BLOCK.get().defaultBlockState(), 3);
			level.getLightEngine().checkBlock(below);
		}
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		this.updateLight(level, pos);
		super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		this.updateLight(level, pos);
		super.onPlace(state, level, pos, oldState, movedByPiston);
	}
}
