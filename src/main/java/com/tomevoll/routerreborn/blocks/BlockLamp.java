package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.ModBlocks;

import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;

public class BlockLamp extends Block {

	public BlockLamp() {
		super(Properties.create(Material.DIRT).sound(SoundType.METAL).strength(2.0f));
		this.setRegistryName("lamp");
	}

	@Override
	public boolean canConnectRedstone(BlockState state, BlockGetter world, BlockPos pos, Direction side) {
		return true;
	}

	@Override
	public boolean isSignalSource(BlockState state) {
		return false;
	}

	@Override
	@SuppressWarnings("deprecation")
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		final List<ItemStack> lst = super.getDrops(state, builder);

		lst.add(new ItemStack(this));

		return lst;

	}

	@Override
	public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos) {
		final BlockState	downState	= world.getBlockState(pos.below());
		final Block			bl			= downState.getBlock();
		if ((bl instanceof BlockLight))
			return 15;
		else
			return 0;
	}

	@SuppressWarnings("deprecation")
	@Override
	public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {

		final int			rstone		= worldIn.getStrongPower(pos);

		final BlockState	downState	= worldIn.getBlockState(pos.below());
		if (rstone > 0) {
			final Block bl = downState.getBlock();
			if ((bl instanceof BlockLight)) {
				worldIn.removeBlock(pos.below(), false);
				worldIn.getLightEngine().checkBlock(pos.below());
			}
		} else {
			final BlockState bl = worldIn.getBlockState(pos.below());
			if (bl.isAir()) {
				worldIn.setBlock(pos.below(), ModBlocks.LIGHT_BLOCK.defaultBlockState(), 3);
				worldIn.getLightEngine().checkBlock(pos.below());
			}
		}
		super.neighborChanged(state, worldIn, pos, blockIn, fromPos, isMoving);
	}

	@SuppressWarnings("deprecation")
	@Override
	public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
		final int			rstone		= worldIn.getStrongPower(pos);

		final BlockState	downState	= worldIn.getBlockState(pos.below());
		if (rstone > 0) {
			final Block bl = downState.getBlock();
			if ((bl instanceof BlockLight)) {
				worldIn.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), 3);
				worldIn.getLightEngine().checkBlock(pos.below());
			}
		} else {
			final BlockState bl = worldIn.getBlockState(pos.below());
			if (bl.isAir()) {
				worldIn.setBlock(pos.below(), ModBlocks.LIGHT_BLOCK.defaultBlockState(), 3);
				worldIn.getLightEngine().checkBlock(pos.below());
			}
		}
		super.onPlace(state, worldIn, pos, oldState, isMoving);
	}

	@Override
	public void onNeighborChange(BlockState state, LevelReader world, BlockPos pos, BlockPos neighbor) {
		super.onNeighborChange(state, world, pos, neighbor);
	}

}
