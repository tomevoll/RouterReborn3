package com.tomevoll.routerreborn.renderer;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tomevoll.routerreborn.RouterReborn;
import com.tomevoll.routerreborn.iface.ICammo;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Conduits: while the player holds the camouflage item, a camouflaged conduit shows its real model (see
 * {@link CamoBlockStateModel}) and this draws a translucent "ghost" box around the block so the camouflaged space is still
 * visible. Faces towards other camouflaged conduits and solid blocks are skipped ({@link ICammo#shouldRender(Direction)}).
 */
public class TileCammoRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, TileCammoRenderer.State> {
	public static final Identifier BLANK = Identifier.fromNamespaceAndPath(RouterReborn.MODID, "textures/block/blank.png");

	public TileCammoRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.sides = 0;
		if (blockEntity instanceof final ICammo cammo && cammo.hasCammo() && !cammo.showCammo())
			for (final Direction dir : Direction.values())
				if (cammo.shouldRender(dir))
					state.sides |= 1 << dir.ordinal();
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.sides == 0)
			return;
		final int sides = state.sides;
		final int light = state.lightCoords;
		final int color = 0x80FFFFFF; // alpha 0.5
		// shrink a hair so no face is ever coplanar with a neighbouring block's face (z-fighting)
		poseStack.pushPose();
		poseStack.translate(0.5f, 0.5f, 0.5f);
		poseStack.scale(0.996f, 0.996f, 0.996f);
		poseStack.translate(-0.5f, -0.5f, -0.5f);
		collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(BLANK), (pose, buffer) -> {
			if ((sides & (1 << Direction.NORTH.ordinal())) != 0)
				face(buffer, pose, color, light, 0, 0, 0, 0, 1, 0, 1, 1, 0, 1, 0, 0, 0, 0, -1);
			if ((sides & (1 << Direction.SOUTH.ordinal())) != 0)
				face(buffer, pose, color, light, 1, 0, 1, 1, 1, 1, 0, 1, 1, 0, 0, 1, 0, 0, 1);
			if ((sides & (1 << Direction.WEST.ordinal())) != 0)
				face(buffer, pose, color, light, 0, 0, 1, 0, 1, 1, 0, 1, 0, 0, 0, 0, -1, 0, 0);
			if ((sides & (1 << Direction.EAST.ordinal())) != 0)
				face(buffer, pose, color, light, 1, 0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1, 1, 0, 0);
			if ((sides & (1 << Direction.DOWN.ordinal())) != 0)
				face(buffer, pose, color, light, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1, 0, 1, 0, -1, 0);
			if ((sides & (1 << Direction.UP.ordinal())) != 0)
				face(buffer, pose, color, light, 0, 1, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 0);
		});
		poseStack.popPose();
	}

	private static void face(VertexConsumer buffer, PoseStack.Pose pose, int color, int light, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2,
			float x3, float y3, float z3, float nx, float ny, float nz) {
		buffer.addVertex(pose, x0, y0, z0).setColor(color).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
		buffer.addVertex(pose, x1, y1, z1).setColor(color).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
		buffer.addVertex(pose, x2, y2, z2).setColor(color).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
		buffer.addVertex(pose, x3, y3, z3).setColor(color).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
	}

	public static class State extends BlockEntityRenderState {
		/** bit mask of {@link Direction#ordinal()} faces to draw */
		public int sides;
	}
}
