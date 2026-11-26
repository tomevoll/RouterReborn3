package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileFurnace;

import java.util.Random;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockFurnace extends AbstractBlockMachine {

	public BlockFurnace() {
		super();
		this.setRegistryName("furnace");

	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, Random rand) {

		/*
		 * if (stateIn.get(RUNNING)) { double d0 = ((double) pos.getX()) + 0.5D; double d1 = ((double) pos.getY()) + 0.5D; double d2 = ((double) pos.getZ()) + 0.7D; if (rand.nextDouble() < 0.1D) { //worldIn.playSound(d0, d1, d2,
		 * SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 1.0F, 1.0F, false); }
		 * 
		 * Direction direction = stateIn.get(FACING); Direction.Axis direction$axis = direction.getAxis(); double d4 = rand.nextDouble() * 0.6D - 0.3D; double d5 = direction$axis == Direction.Axis.X ? ((double) direction.getStepX()) *
		 * 0.52D : d4; double d6 = rand.nextDouble() * 6.0D / 16.0D; double d7 = direction$axis == Direction.Axis.Z ? ((double) direction.getStepZ()) * 0.52D : d4; //worldIn.addParticle(ParticleTypes.SMOKE, d0 + d5, d1 + d6, d2 + d7,
		 * 0.0D, 0.0D, 0.0D); //worldIn.addParticle(ParticleTypes.FLAME, d0 + d5, d1 + d6, d2 + d7, 0.0D, 0.0D, 0.0D); }
		 */
	}

	@Override
	protected BlockEntity onCreateTileEntity(BlockState state, BlockGetter world) {
		return new TileFurnace();
	}

}
