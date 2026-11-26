package com.tomevoll.routerreborn.blocks;

import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * Light-emitting water source placed by the wall lamp in front of it (ModBlocks passes vanilla {@code Fluids.WATER}
 * and light level 15). The old version also carried a TileEntityLightHor, but the lamp never registered itself as
 * owner of water lights, so that block entity did nothing and was dropped.
 */
public class BlockFluidLight extends LiquidBlock {
	public BlockFluidLight(FlowingFluid fluid, Properties properties) {
		super(fluid, properties);
	}
}
