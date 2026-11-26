package com.tomevoll.routerreborn.renderer;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.mojang.datafixers.util.Pair;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.ColorHandler;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraftforge.client.model.data.IModelData;

public class ModelbakeClass implements BakedModel {
	private final BakedModel		baseModel;
	Map<BlockState, BakedModel>	map	= new HashMap<BlockState, BakedModel>();
	public ModelResourceLocation	res;

	public ModelbakeClass(BakedModel model, ModelResourceLocation res) {
		this.res = res;
		this.wrapped = model;
	}

	@Override
	public boolean doesHandlePerspectives() {
		return this.wrapped.doesHandlePerspectives();
	}

	@SuppressWarnings("deprecation")
	@Override
	public ItemTransforms getTransforms() {
		return this.wrapped.getTransforms();
	}

	@Override
	public List<Pair<BakedModel, RenderType>> getLayerModels(ItemStack itemStack, boolean fabulous) {
		return this.wrapped.getLayerModels(itemStack, fabulous);
	}

	private BakedModel getModel(BlockState state) {
		if (this.map.containsKey(state))
			return this.map.get(state);
		else
			return this.wrapped;
	}

	@Override
	public ItemOverrides getOverrides() {
		return this.wrapped.getOverrides();
	}

	@SuppressWarnings("deprecation")
	@Override
	public TextureAtlasSprite getParticleIcon() {
		return this.wrapped.getParticleIcon();
	}

	@SuppressWarnings("deprecation")
	@Override
	public List<BakedQuad> getQuads(BlockState state, Direction side, Random rand) {
		return this.getModel(state).getQuads(state, side, rand);
	}

	@Override
	@SuppressWarnings("deprecation")
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @Nonnull Random rand, @Nonnull IModelData extraData) {
		final Minecraft				mc			= Minecraft.getInstance();
		final LocalPlayer	player		= mc.player;
		final ItemStack				heldItem	= player.getMainHandItem();

		if ((heldItem.isEmpty()) || (heldItem.getItem() != null && !heldItem.getItem().equals(ModBlocks.ITEM_CAMMO.getItem()))) {

			final BlockState s = extraData.getData(TileConduit.BLOCKSTATE);
			if (s != null) {
				// int color = extraData.getData(TileConduit.STATECOLOR);
				ColorHandler.INSTANCE.setColor(state, s);

				this.setModel(state, Minecraft.getInstance().getBlockRenderer().getBlockModel(s));
				return this.getModel(state).getQuads(s, side, rand);

			} else {
				this.removeModel(state);
				ColorHandler.INSTANCE.setColor(state, null);
			}
		}

		return this.wrapped.getQuads(state, side, rand);
	}

	@Override
	public boolean useAmbientOcclusion() {
		return this.wrapped.useAmbientOcclusion();
	}

	@Override
	public boolean useAmbientOcclusion(BlockState state) {
		return this.getModel(state).useAmbientOcclusion(state);
	}

	@Override
	public boolean isCustomRenderer() {
		return this.wrapped.isCustomRenderer();
	}

	@Override
	public boolean isGui3d() {
		return this.wrapped.isGui3d();
	}

	@Override
	public boolean isLayered() {
		return this.wrapped.isLayered();
	}

	@Override
	public boolean usesBlockLight() {
		return this.wrapped.usesBlockLight();
	}

	private void removeModel(BlockState state) {
		this.map.remove(state);
	}

	private void setModel(BlockState state, BakedModel model) {
		if (this.map.containsKey(state))
			this.map.replace(state, model);
		else
			this.map.put(state, model);

	}

	/*
	 * @Override public List<BakedQuad> getQuads(BlockState state, Direction side, Random rand) {
	 * 
	 * state.getBlock().get
	 * 
	 * ResourceLocation res = state.get(BlockConduit.COPIEDBLOCK); if(res != null) { Block test = ForgeRegistries.BLOCKS.getValue(res); if(test != null) return
	 * Minecraft.getInstance().getBlockRenderer().getBlockModel(test.defaultBlockState()).getQuads(test.defaultBlockState(), side, rand); }
	 * 
	 * 
	 * 
	 * if(!Minecraft.getInstance().player.getMainHandItem().getItem().equals(ModBlocks.ITEM_WRENCH.getItem())) { Block test = ForgeRegistries.BLOCKS.getValue(Blocks.ACACIA_LOG.getBlock().getRegistryName()); return
	 * Minecraft.getInstance().getBlockRenderer().getBlockModel(test.defaultBlockState()).getQuads(test.defaultBlockState(), side, rand); } else return baseModel.getQuads(state, side, rand);//
	 * Minecraft.getInstance().getBlockRenderer().getBlockModel(Blocks.STONE.defaultBlockState()).getQuads(state, side, rand);
	 * 
	 * //return new ArrayList<BakedQuad>() ; //baseModel.getQuads(state, side, rand); }
	 */

}
