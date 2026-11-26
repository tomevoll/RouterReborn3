package com.tomevoll.routerreborn.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.tileentity.TileEntityRouter;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;

public class TileSpecialRouterRenderer<T extends BlockEntity> extends BlockEntityRenderer<T> {
	private static BakedModel		routerModel;
	// private static Random random = new Random();
	public static final BlockState	state	= ModBlocks.BLOCK_ROUTER.defaultBlockState();

	public TileSpecialRouterRenderer(BlockEntityRenderDispatcher rendererDispatcherIn) {
		super(rendererDispatcherIn);

	}

	@Override
	public boolean shouldRenderOffScreen(T te) {
		return false;
	}

	@SuppressWarnings("deprecation")
	@Override
	public void render(T tileEntityIn, float partialTicks, MatrixStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {

		final Minecraft			mc			= Minecraft.getInstance();
		final TileEntityRouter	tile		= (TileEntityRouter) tileEntityIn;

		final long				time		= System.currentTimeMillis();
		final float				angle		= (time / 20) % 360;
		final Quaternion		rotation	= Vector3f.YP.rotationDegrees(angle);

		final ItemStack			stack		= tile == null ? ItemStack.EMPTY : tile.getInOutSlotStack();

		if (routerModel == null)
			routerModel = mc.getBlockRenderer().getBlockModel(state);

		// mc.getBlockRenderer().getModelRenderer().tesselateWithAO(mc.player.level, routerModel, state, tile.getBlockPos(), matrixStack, buffer.getBuffer(RenderType.translucentNoCrumbling()), true, random, 0,
		// combinedOverlay);// .renderModel(matrixStack.getLast(), buffer.getBuffer(RenderType.translucent()), ModBlocks.BLOCK_ROUTER.defaultBlockState(), bl, 0f, 0f, 0f, combinedLight, combinedOverlay);

		if (!stack.isEmpty()) {
			final BlockPos	blockPos	= tile.getBlockPos().add(.5, .5, .5);
			final double	distance	= Math.sqrt(blockPos.distSqr(mc.player.blockPosition()));

			if (distance < 10) {
				matrixStack.pushPose();
				matrixStack.translate(.5, .5, .5);
				matrixStack.rotate(rotation);
				matrixStack.scale(.55f, .55f, .55f);
				// matrixStack.translate(0, -0.25, 0);
				final net.minecraft.client.renderer.entity.ItemRenderer	itemRenderer	= Minecraft.getInstance().getItemRenderer();
				final BakedModel									ibakedmodel		= itemRenderer.getModel(stack, null, null);
				itemRenderer.renderItem(stack, ItemTransforms.TransformType.FIXED, false, matrixStack, buffer, combinedLight, combinedOverlay, ibakedmodel);
				matrixStack.popPose();
				RenderSystem._disableBlend();
				RenderSystem._disableAlphaTest();
				Minecraft.getInstance().getTextureManager().bindTexture(TextureAtlas.LOCATION_PARTICLES);
			}
		}

	}

	/*
	 * 
	 * public void renderItem(ItemStack itemStackIn, ItemTransforms.TransformType transformTypeIn, boolean leftHand, MatrixStack matrixStackIn, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, BakedModel
	 * modelIn) { net.minecraft.client.renderer.entity.ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
	 * 
	 * if (!itemStackIn.isEmpty()) { matrixStackIn.pushPose(); boolean flag = transformTypeIn == ItemTransforms.TransformType.GUI || transformTypeIn == ItemTransforms.TransformType.GROUND || transformTypeIn ==
	 * ItemTransforms.TransformType.FIXED; if (itemStackIn.getItem() == Items.TRIDENT && flag) { modelIn = itemRenderer.getItemModelShaper().getModelManager().getModel(new ModelResourceLocation("minecraft:trident#inventory")); }
	 * 
	 * modelIn = net.minecraftforge.client.ForgeHooksClient.handleCameraTransforms(matrixStackIn, modelIn, transformTypeIn, leftHand); matrixStackIn.translate(-0.5D, -0.5D, -0.5D); if (!modelIn.isCustomRenderer() && (itemStackIn.getItem()
	 * != Items.TRIDENT || flag)) { boolean flag1; if (transformTypeIn != ItemTransforms.TransformType.GUI && !transformTypeIn.firstPerson() && itemStackIn.getItem() instanceof BlockItem) { Block block = ((BlockItem)
	 * itemStackIn.getItem()).getBlock(); flag1 = !(block instanceof BreakableBlock) && !(block instanceof StainedGlassPaneBlock); } else { flag1 = true; } if (modelIn.isLayered()) {
	 * net.minecraftforge.client.ForgeHooksClient.drawItemLayered(itemRenderer, modelIn, itemStackIn, matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn, flag1); } else { RenderType rendertype =
	 * RenderTypeLookup.getRenderType(itemStackIn, flag1); IVertexBuilder ivertexbuilder; if (itemStackIn.getItem() == Items.COMPASS && itemStackIn.hasEffect()) { matrixStackIn.pushPose(); MatrixStack.Entry matrixstack$entry =
	 * matrixStackIn.getLast(); if (transformTypeIn == ItemTransforms.TransformType.GUI) { matrixstack$entry.getMatrix().mul(0.5F); } else if (transformTypeIn.firstPerson()) { matrixstack$entry.getMatrix().mul(0.75F); }
	 * 
	 * if (flag1) { ivertexbuilder = net.minecraft.client.renderer.entity.ItemRenderer.getDirectGlintVertexBuilder(bufferIn, rendertype, matrixstack$entry); } else { ivertexbuilder =
	 * net.minecraft.client.renderer.entity.ItemRenderer.getGlintVertexBuilder(bufferIn, rendertype, matrixstack$entry); }
	 * 
	 * matrixStackIn.popPose(); } else if (flag1) { ivertexbuilder = net.minecraft.client.renderer.entity.ItemRenderer.getEntityGlintVertexBuilder(bufferIn, rendertype, true, itemStackIn.hasEffect()); } else { ivertexbuilder =
	 * net.minecraft.client.renderer.entity.ItemRenderer.getBuffer(bufferIn, rendertype, true, itemStackIn.hasEffect()); }
	 * 
	 * itemRenderer.renderModel(modelIn, itemStackIn, combinedLightIn, combinedOverlayIn, matrixStackIn, ivertexbuilder); } } else { itemStackIn.getItem().getItemStackTileEntityRenderer().renderByItem(itemStackIn, transformTypeIn,
	 * matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn); }
	 * 
	 * matrixStackIn.popPose(); } }
	 */
}
