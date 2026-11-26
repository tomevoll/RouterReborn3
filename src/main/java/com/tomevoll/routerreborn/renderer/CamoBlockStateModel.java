package com.tomevoll.routerreborn.renderer;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.data.ModelData;

/**
 * Replaces the old ModelbakeClass + RenderRegistryClient: wraps the baked model of every conduit block state. When the
 * conduit's model data ({@link TileConduit#BLOCKSTATE}) carries a camouflage block, the camouflage block's model is drawn
 * instead, unless the player holds the camouflage item in the main hand (the conduit re-renders its chunk section when that
 * changes). Tinting of the camouflage block is done by {@link com.tomevoll.routerreborn.blocks.ColorHandler}.
 */
public class CamoBlockStateModel implements BlockStateModel {
	private final BlockStateModel wrapped;

	public CamoBlockStateModel(BlockStateModel wrapped) {
		this.wrapped = wrapped;
	}

	/** {@link ModelEvent.ModifyBakingResult} listener: wrap all states of the three conduit blocks. */
	public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
		final ModelBakery.BakingResult results = event.getResults();
		for (final Block block : List.<Block>of(ModBlocks.ITEM_CONDUIT_BLOCK.get(), ModBlocks.ENERGY_CONDUIT_BLOCK.get(), ModBlocks.ROUTER_CONDUIT_BLOCK.get()))
			for (final BlockState state : block.getStateDefinition().getPossibleStates())
				results.blockStateModels().computeIfPresent(state, (s, model) -> model instanceof CamoBlockStateModel ? model : new CamoBlockStateModel(model));
	}

	/** The camouflage state to draw instead of the conduit, or null to draw the conduit itself. */
	static @Nullable BlockState activeCamo(@Nullable ModelData data) {
		if (data == null || !data.has(TileConduit.BLOCKSTATE))
			return null;
		final BlockState camo = data.get(TileConduit.BLOCKSTATE);
		if (camo == null || camo.isAir())
			return null;
		final LocalPlayer player = Minecraft.getInstance().player;
		if (player != null && player.getMainHandItem().is(ModBlocks.ITEM_CAMMO.get()))
			return null;
		return camo;
	}

	private static BlockStateModel modelOf(BlockState state) {
		return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
		this.wrapped.collectParts(random, output);
	}

	@Override
	public void collectParts(RandomSource random, List<BlockStateModelPart> output, ModelData data) {
		final BlockState camo = activeCamo(data);
		if (camo != null) {
			final BlockStateModel camoModel = modelOf(camo);
			if (!(camoModel instanceof CamoBlockStateModel)) { // never nest camouflaged conduits
				camoModel.collectParts(random, output, ModelData.EMPTY);
				return;
			}
		}
		this.wrapped.collectParts(random, output, data);
	}

	@Override
	@SuppressWarnings("deprecation")
	public Material.Baked particleMaterial() {
		return this.wrapped.particleMaterial();
	}

	@Override
	public Material.Baked particleMaterial(ModelData data) {
		final BlockState camo = activeCamo(data);
		if (camo != null)
			return modelOf(camo).particleMaterial(ModelData.EMPTY);
		return this.wrapped.particleMaterial(data);
	}

	@Override
	public int materialFlags() {
		return this.wrapped.materialFlags();
	}
}
