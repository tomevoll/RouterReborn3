package com.tomevoll.routerreborn.blocks;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Invisible light-emitting air below a {@link BlockLamp}; extends itself downwards through air and disappears when the
 * block above is no longer a lamp/light. Properties (air, no collision, light 15) come from {@link ModBlocks}.
 */
public class BlockLight extends Block {
	public BlockLight(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
		return 15;
	}

	@Override
	protected int getLightDampening(BlockState state) {
		return 0;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	private static boolean isValidBlockAbove(Block block) {
		return block instanceof BlockLight || block instanceof BlockLamp;
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		if (!isValidBlockAbove(level.getBlockState(pos.above()).getBlock())) {
			level.removeBlock(pos, false);
			level.getLightEngine().checkBlock(pos);
		} else {
			final BlockPos below = pos.below();
			if (below.getY() > level.getMinY() && level.getBlockState(below).getBlock() instanceof AirBlock) {
				level.setBlock(below, ModBlocks.LIGHT_BLOCK.get().defaultBlockState(), 3);
				level.getLightEngine().checkBlock(below);
			}
		}
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		final BlockPos below = pos.below();
		if (level.getBlockState(below).isAir()) {
			level.setBlock(below, ModBlocks.LIGHT_BLOCK.get().defaultBlockState(), 3);
			level.getLightEngine().checkBlock(below);
		}
	}
}
