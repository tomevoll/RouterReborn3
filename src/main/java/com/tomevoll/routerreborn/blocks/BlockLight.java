package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.ModBlocks;

import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class BlockLight extends Block {
	public BlockLight() {
		super(Properties.create(Material.AIR).lightLevel(blockState -> 15).doesNotBlockMovement().noDrops().setAirSupply());
		this.setRegistryName("airlight");
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter reader, BlockPos pos) {
		return Shapes.empty();
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	public int getLightEmission() {

		return 15;
	}

	@Override
	public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos) {
		// Block block = world.getBlockState(pos).getBlock();
		// if (block != this) {
		// return block.getLightEmission(state, world, pos);
		// }
		return this.getLightEmission();
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {

		return 0;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	public boolean isAir(BlockState state) {
		return true;

	}

	private boolean isValidBlockAbove(Block block) {
		return block instanceof BlockLight || block instanceof BlockLamp;
	}

	@Override
	public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {

		final BlockState	upState	= worldIn.getBlockState(pos.above());
		Block				bl		= upState.getBlock();

		if (!this.isValidBlockAbove(bl)) {
			// worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);//
			worldIn.removeBlock(pos, false);
			worldIn.getLightEngine().checkBlock(pos);
		} else {
			bl = worldIn.getBlockState(pos.below()).getBlock();
			if (pos.below().getY() > 0)
				if (bl instanceof AirBlock) {
					worldIn.setBlock(pos.below(), ModBlocks.LIGHT_BLOCK.defaultBlockState(), 3);
					worldIn.getLightEngine().checkBlock(pos.below());
				}
		}
	}

	@SuppressWarnings("deprecation")
	@Override
	public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
		final BlockState bl = worldIn.getBlockState(pos.below());
		if (bl.isAir()) {
			worldIn.setBlock(pos.below(), ModBlocks.LIGHT_BLOCK.defaultBlockState(), 3);
			worldIn.getLightEngine().checkBlock(pos.below());
		}
	}

}
