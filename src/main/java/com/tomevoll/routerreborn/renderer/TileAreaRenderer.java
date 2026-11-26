package com.tomevoll.routerreborn.renderer;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tomevoll.routerreborn.RouterReborn;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRangeSelectTile;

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
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Quarry / tree farm / harvester: when "show range" is on, draws the work area as a translucent green slab (one block high,
 * at the configured Y offset) with a dark outline.
 */
public class TileAreaRenderer<T extends BlockEntity & IGuiRangeSelectTile> implements BlockEntityRenderer<T, TileAreaRenderer.State> {
	public static final Identifier	AREA_TINT		= Identifier.fromNamespaceAndPath(RouterReborn.MODID, "textures/block/areatint.png");
	private static final int		FILL_COLOR		= ARGB.colorFromFloat(0.6f, 0f, 1f, 0f);
	private static final int		LINE_COLOR		= ARGB.colorFromFloat(0.4f, 0f, 0.2f, 0f);

	public TileAreaRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public int getViewDistance() {
		return 256;
	}

	@Override
	public void extractRenderState(T tile, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPosition, breakProgress);
		state.show = tile.getShowRange();
		if (!state.show)
			return;
		state.west = tile.getRange(Direction.WEST);
		state.north = tile.getRange(Direction.NORTH);
		state.sizeX = tile.getRange(Direction.WEST) + tile.getRange(Direction.EAST) + 1;
		state.sizeZ = tile.getRange(Direction.NORTH) + tile.getRange(Direction.SOUTH) + 1;
		state.offsetY = tile.getOffsetY();
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.show)
			return;
		poseStack.pushPose();
		poseStack.translate(-state.west, state.offsetY, -state.north);

		final int light = state.lightCoords;
		// filled box
		{
			final float x = -0.001f, y = -0.001f, z = -0.001f;
			final float x1 = x + state.sizeX + 0.002f, y1 = y + 1.002f, z1 = z + state.sizeZ + 0.002f;
			collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(AREA_TINT), (pose, b) -> {
				quad(b, pose, light, x, y, z, x, y1, z, x1, y1, z, x1, y, z, 0, 0, -1); // north
				quad(b, pose, light, x, y1, z1, x, y, z1, x1, y, z1, x1, y1, z1, 0, 0, 1); // south
				quad(b, pose, light, x, y1, z, x, y, z, x, y, z1, x, y1, z1, -1, 0, 0); // west
				quad(b, pose, light, x1, y, z, x1, y1, z, x1, y1, z1, x1, y, z1, 1, 0, 0); // east
				quad(b, pose, light, x, y, z, x1, y, z, x1, y, z1, x, y, z1, 0, -1, 0); // bottom
				quad(b, pose, light, x, y1, z1, x1, y1, z1, x1, y1, z, x, y1, z, 0, 1, 0); // top
			});
		}
		// outline
		{
			final float x = -0.0001f, y = -0.0001f, z = -0.0001f;
			final float x1 = x + state.sizeX + 0.0002f, y1 = y + 1.004f, z1 = z + state.sizeZ + 0.0002f;
			collector.submitCustomGeometry(poseStack, RenderTypes.linesTranslucent(), (pose, b) -> {
				// top
				line(b, pose, x, y1, z, x1, y1, z);
				line(b, pose, x1, y1, z, x1, y1, z1);
				line(b, pose, x1, y1, z1, x, y1, z1);
				line(b, pose, x, y1, z1, x, y1, z);
				// bottom
				line(b, pose, x1, y, z, x1, y, z1);
				line(b, pose, x1, y, z1, x, y, z1);
				line(b, pose, x, y, z1, x, y, z);
				line(b, pose, x, y, z, x1, y, z);
				// edges
				line(b, pose, x1, y, z1, x1, y1, z1);
				line(b, pose, x1, y, z, x1, y1, z);
				line(b, pose, x, y, z1, x, y1, z1);
				line(b, pose, x, y, z, x, y1, z);
			});
		}
		poseStack.popPose();
	}

	private static void quad(VertexConsumer b, PoseStack.Pose pose, int light, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3,
			float y3, float z3, float nx, float ny, float nz) {
		b.addVertex(pose, x0, y0, z0).setColor(FILL_COLOR).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
		b.addVertex(pose, x1, y1, z1).setColor(FILL_COLOR).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
		b.addVertex(pose, x2, y2, z2).setColor(FILL_COLOR).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
		b.addVertex(pose, x3, y3, z3).setColor(FILL_COLOR).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
	}

	private static void line(VertexConsumer b, PoseStack.Pose pose, float x0, float y0, float z0, float x1, float y1, float z1) {
		float nx = x1 - x0, ny = y1 - y0, nz = z1 - z0;
		final float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
		if (len > 0) {
			nx /= len;
			ny /= len;
			nz /= len;
		}
		b.addVertex(pose, x0, y0, z0).setColor(LINE_COLOR).setNormal(pose, nx, ny, nz).setLineWidth(1.0f);
		b.addVertex(pose, x1, y1, z1).setColor(LINE_COLOR).setNormal(pose, nx, ny, nz).setLineWidth(1.0f);
	}

	public static class State extends BlockEntityRenderState {
		public boolean	show;
		public int		west, north, sizeX, sizeZ, offsetY;
	}
}
