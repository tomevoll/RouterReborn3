package com.tomevoll.routerreborn.renderer;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.RouterReborn;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;

/**
 * Storage barrel front: the stored item (or map), the count line, the item name and a lock icon. Fades out between 15 and 20
 * blocks. Transform chain kept from the 1.16 renderer.
 */
public class TileBarrelRenderer implements BlockEntityRenderer<TileEntityBarrel, TileBarrelRenderer.State> {
	public static final Identifier	LOCK_TEXTURE	= Identifier.fromNamespaceAndPath(RouterReborn.MODID, "textures/block/lockgray.png");
	static final float				RENDER_DISTANCE	= 20f;

	private final ItemModelResolver	itemModelResolver;
	private final Font				font;

	public TileBarrelRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
		this.font = context.font();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(TileEntityBarrel tile, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPosition, breakProgress);
		state.visible = false;
		state.item.clear();
		state.isMap = false;

		final ItemStack stack = tile.slot == null ? ItemStack.EMPTY : tile.slot;
		if (stack.isEmpty() && !tile.locked)
			return;

		final double distance = Math.sqrt(Vec3.atCenterOf(tile.getBlockPos()).distanceToSqr(cameraPosition));
		if (distance > RENDER_DISTANCE)
			return;

		state.visible = true;
		state.facing = tile.getDir();
		state.locked = tile.locked;
		state.empty = stack.isEmpty();
		state.alpha = 1.0f;
		if (distance > RENDER_DISTANCE - 5f)
			state.alpha = Math.max(1f - (float) ((distance - (RENDER_DISTANCE - 5f)) / 6), 0.05f);
		if (state.empty)
			return;

		final MapId mapId = stack.get(DataComponents.MAP_ID);
		final MapItemSavedData mapData = mapId == null || tile.getLevel() == null ? null : MapItem.getSavedData(mapId, tile.getLevel());
		if (mapData != null) {
			Minecraft.getInstance().getMapRenderer().extractRenderState(mapId, mapData, state.map);
			state.isMap = true;
		} else
			this.itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.GUI, tile.getLevel(), null, (int) tile.getBlockPos().asLong());

		state.textAlpha = state.alpha;
		if (Config.RENDERING.AlternativeRenderBarrel.get())
			state.textAlpha = tile.textAlpha;
		state.textTop = tile.getRenderTextTop();
		state.textName = tile.getRenderTextItemNAme();
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.visible)
			return;

		poseStack.pushPose();
		poseStack.translate(0.5f, 0.5f, 0.5f);
		poseStack.rotateDegrees(Axis.YP, switch (state.facing) {
		case WEST -> 90f;
		case SOUTH -> 180f;
		case EAST -> -90f;
		default -> 0f;
		});
		poseStack.translate(0, 0, -0.45f);
		poseStack.scale(0.55f, 0.55f, 0.01f);
		poseStack.rotateDegrees(Axis.YP, 180f);
		submitFront(state, poseStack, collector, this.font);
		poseStack.popPose();
	}

	/** Lock, stored item and the two text lines, in the barrel-front space set up by {@link #submit}. Shared with the item renderer. */
	public static void submitFront(State state, PoseStack poseStack, SubmitNodeCollector collector, Font font) {

		if (state.locked) {
			poseStack.pushPose();
			poseStack.translate(0, -1.4f, 0f);
			submitLock(poseStack, collector, state.lightCoords, state.alpha);
			poseStack.popPose();
		}

		if (!state.empty) {
			if (state.isMap) {
				poseStack.pushPose();
				poseStack.rotateDegrees(Axis.ZP, 180f);
				poseStack.scale(0.0078125f, 0.0078125f, 0.0078125f);
				poseStack.translate(64f, -64f, 0);
				poseStack.rotateDegrees(Axis.YP, 180f);
				final MapRenderer mapRenderer = Minecraft.getInstance().getMapRenderer();
				mapRenderer.render(state.map, poseStack, collector, true, state.lightCoords);
				poseStack.popPose();
			} else if (!state.item.isEmpty()) {
				poseStack.pushPose();
				// normals = the pure rotation of the barrel front (no squash): faces are lit like world blocks seen from the
				// front (top bright, sides darker), as in the inventory, instead of the squashed / flipped normals
				final PoseStack.Pose last = poseStack.last();
				last.normal().set(new Matrix4f(last.pose()).normalize3x3(new Matrix3f()));
				state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}

			if (state.textAlpha > 0.01f) {
				poseStack.pushPose();
				final int color = ((int) (255 * state.textAlpha) << 24) | 0xFFFFFF;

				poseStack.pushPose();
				poseStack.rotateDegrees(Axis.YP, 180f);
				poseStack.rotateDegrees(Axis.ZP, 180f);
				poseStack.translate(0.0f, -0.82f, -5.2f);
				poseStack.scale(0.02f, 0.02f, 1);
				submitText(font, poseStack, collector, state.textTop, color, state.lightCoords);
				poseStack.popPose();

				poseStack.translate(0, -1.4f, 0f);

				if (state.textName != null) {
					poseStack.pushPose();
					final int width = font.width(state.textName);
					poseStack.translate(0.0f, 0.71f, 5.2f);
					final float scale = Math.min(1.5f / (width + 10), 0.02f);
					poseStack.rotateDegrees(Axis.YP, 180f);
					poseStack.rotateDegrees(Axis.ZP, 180f);
					poseStack.scale(scale, scale, 1);
					poseStack.translate(0, -(scale * 200f), 0);
					submitText(font, poseStack, collector, state.textName, color, state.lightCoords);
					poseStack.popPose();
				}
				poseStack.popPose();
			}
		}
	}

	private static void submitText(Font font, PoseStack poseStack, SubmitNodeCollector collector, @Nullable String text, int color, int light) {
		if (text == null || text.isEmpty())
			return;
		final float width = font.width(text);
		collector.submitText(poseStack, -width / 2f, 0.5f, FormattedCharSequence.forward(text, Style.EMPTY), false, Font.DisplayMode.POLYGON_OFFSET, light, color, 0, 0);
	}

	private static void submitLock(PoseStack poseStack, SubmitNodeCollector collector, int light, float alpha) {
		poseStack.pushPose();
		poseStack.translate(0.6f, 2.04f, 4.9f);
		poseStack.scale(0.2f, 0.2f, 0.2f);
		final int color = ((int) (255 * alpha) << 24) | 0xFFFFFF;
		collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(LOCK_TEXTURE), (pose, buffer) -> {
			vertex(buffer, pose, 0, 0, 1, 1, 1, color, light);
			vertex(buffer, pose, 1, 0, 1, 0, 1, color, light);
			vertex(buffer, pose, 1, 1, 1, 0, 0, color, light);
			vertex(buffer, pose, 0, 1, 1, 1, 0, color, light);
		});
		poseStack.popPose();
	}

	static void vertex(com.mojang.blaze3d.vertex.VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color, int light) {
		buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 0, 1);
	}

	public static class State extends BlockEntityRenderState {
		public boolean						visible;
		public Direction					facing	= Direction.NORTH;
		public boolean						locked;
		public boolean						empty;
		public float						alpha;
		public float						textAlpha;
		public boolean						isMap;
		public final MapRenderState			map		= new MapRenderState();
		public final ItemStackRenderState	item	= new ItemStackRenderState();
		public @Nullable String				textTop;
		public @Nullable String				textName;
	}
}
