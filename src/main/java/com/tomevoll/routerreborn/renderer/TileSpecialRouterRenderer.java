package com.tomevoll.routerreborn.renderer;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tomevoll.routerreborn.tileentity.TileEntityRouter;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Router: the block itself is a normal (translucent) block model; this renders the item in the in/out slot spinning inside
 * the glass when the camera is closer than 10 blocks.
 */
public class TileSpecialRouterRenderer implements BlockEntityRenderer<TileEntityRouter, TileSpecialRouterRenderer.State> {
	private static final double		MAX_DISTANCE	= 10.0;

	private final ItemModelResolver	itemModelResolver;

	public TileSpecialRouterRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(TileEntityRouter tile, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPosition, breakProgress);
		final ItemStack stack = tile.getInOutSlotStack();
		if (stack == null || stack.isEmpty() || !Vec3.atCenterOf(tile.getBlockPos()).closerThan(cameraPosition, MAX_DISTANCE)) {
			state.item.clear();
			return;
		}
		this.itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, tile.getLevel(), null, (int) tile.getBlockPos().asLong());
		state.angle = (System.currentTimeMillis() / 20) % 360;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.item.isEmpty())
			return;
		poseStack.pushPose();
		poseStack.translate(0.5f, 0.5f, 0.5f);
		poseStack.rotateDegrees(Axis.YP, state.angle);
		poseStack.scale(0.55f, 0.55f, 0.55f);
		state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	public static class State extends BlockEntityRenderState {
		public final ItemStackRenderState	item	= new ItemStackRenderState();
		public float						angle;
	}
}
