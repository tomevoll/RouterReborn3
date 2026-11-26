package com.tomevoll.routerreborn.blocks;

import com.tomevoll.routerreborn.tileentity.TileEnergyConduit;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.BlockGetter;

public class BlockEnergyConduit extends BlockConduit {
	public BlockEnergyConduit() {
		super(Properties.create(Material.DIRT).sound(SoundType.METAL).strength(1.0f));

		this.setRegistryName("energyconduit");
	}

	@Override
	public BlockEntity createTileEntity(BlockState state, BlockGetter world) {
		return new TileEnergyConduit();
	}
}
