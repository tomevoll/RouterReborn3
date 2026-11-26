package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.ModBlocks;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;

public class ColorHandler implements BlockColor {
	public static final ColorHandler					INSTANCE	= new ColorHandler();
	private static final Map<BlockState, BlockState>	map			= new HashMap<BlockState, BlockState>();

	/*
	 * (non-Javadoc)
	 * 
	 * @see net.minecraft.client.color.block.BlockColor#colorMultiplier(net.minecraft.block.state.IBlockState, net.minecraft.world.IBlockAccess, net.minecraft.core.BlockPos, int)
	 */
	public static Random								rand		= new Random();

	/**
	 * Register block colors.
	 */
	public static void registerBlockColors() {
		// DEBUG
		System.out.println("Registering block color handler");

		Minecraft.getInstance().getBlockColors().register(INSTANCE, ModBlocks.ITEM_CONDUIT_BLOCK, ModBlocks.ENERGY_CONDUIT_BLOCK);
	}

	@Override
	public int getColor(BlockState state, BlockAndTintGetter worldIn, BlockPos pos, int tintIndex) {

		final BlockState s = this.getState(state);
		if (s.equals(state))
			return 0xFFFFFFFF;

		return Minecraft.getInstance().getBlockColors().getColor(s, worldIn, pos, tintIndex);
		/*
		 * 
		 * BlockColor iblockcolor = this.colors.get(blockStateIn.getBlock().delegate); return iblockcolor == null ? -1 : iblockcolor.getColor(blockStateIn, lightReaderIn, blockPosIn, tintIndexIn);
		 * 
		 * int color = 0xFFFFFFFF;
		 * 
		 * if(map.containsKey(state)) return map.get(state);
		 * 
		 * 
		 * return color;
		 * 
		 */

	}

	private BlockState getState(BlockState state) {
		if (map.containsKey(state))
			return map.get(state);
		else
			return state;

	}

	public void setColor(BlockState state, BlockState ostate) {
		if (ostate == null) {
			map.remove(state);
			return;
		}
		if (map.containsKey(state))
			map.replace(state, ostate);
		else
			map.put(state, ostate);
	}
}
