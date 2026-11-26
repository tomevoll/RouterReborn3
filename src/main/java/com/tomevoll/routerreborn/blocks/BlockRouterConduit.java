package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileRouterConduit;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.BlockGetter;

public class BlockRouterConduit extends BlockConduit {
	public BlockRouterConduit() {
		super(Properties.create(Material.DIRT).sound(SoundType.METAL).strength(1.0f));

		this.setRegistryName("routerconduit");
	}

	@Override
	public BlockEntity createTileEntity(BlockState state, BlockGetter world) {
		return new TileRouterConduit();
	}
}
