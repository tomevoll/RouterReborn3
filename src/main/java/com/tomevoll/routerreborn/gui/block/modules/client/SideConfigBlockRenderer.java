package com.tomevoll.routerreborn.gui.block.modules.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tomevoll.routerreborn.gui.block.modules.ISideConfigTile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Picture-in-picture renderer for the side configuration view: draws the machine's block model rotated by yaw/pitch,
 * then a translucent coloured overlay on every face whose mode isn't NONE (and a highlight on the hovered face).
 * <p>
 * View space (see {@link #viewRotation}): x right, y up, z towards the viewer, cube centred on the origin, 1 unit = 1 block.
 * {@link #project} maps that to GUI pixels exactly like the render does, so the CPU face picking in {@link SideConfigView}
 * matches what is drawn.
 */
public class SideConfigBlockRenderer extends PictureInPictureRenderer<SideConfigBlockRenderer.State> {
	private static final BlockDisplayContext	DISPLAY_CONTEXT	= BlockDisplayContext.create();
	private static final int					FULL_BRIGHT		= 15728880;
	/** Overlay cube half size: a hair bigger than the block so it sits in front of the faces (no z-fighting). */
	private static final float					OVERLAY			= 0.504f;
	private static final float					BORDER			= 0.07f;

	private final BlockModelRenderState			blockModel		= new BlockModelRenderState();
	private @Nullable BlockModelResolver		resolver;

	/**
	 * @param modes   2 bits per face, indexed by {@link Direction#get3DDataValue()}
	 * @param hovered hovered face's 3D data value, or -1
	 * @param scale   GUI pixels per block
	 */
	public record State(BlockState blockState, float yaw, float pitch, int modes, int hovered, int x0, int y0, int x1, int y1, float scale,
			@Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {
		public State(BlockState blockState, float yaw, float pitch, int modes, int hovered, int x0, int y0, int x1, int y1, float scale,
				@Nullable ScreenRectangle scissorArea) {
			this(blockState, yaw, pitch, modes, hovered, x0, y0, x1, y1, scale, scissorArea, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea));
		}

		public int mode(Direction d) {
			return (this.modes >> (d.get3DDataValue() * 2)) & 3;
		}
	}

	// ---- shared math (render + picking) -----------------------------------------------------------------------

	/** Rotation from block space (centred) to view space: yaw around Y first, then pitch around X. */
	public static Quaternionf viewRotation(float yawDeg, float pitchDeg) {
		return new Quaternionf().rotationX((float) Math.toRadians(pitchDeg)).rotateY((float) Math.toRadians(yawDeg));
	}

	/** View-space point -> GUI x/y (centre of the view at cx/cy, {@code scale} GUI pixels per block). */
	public static float[] project(Vector3f v, float cx, float cy, float scale) {
		return new float[] { cx + v.x * scale, cy - v.y * scale };
	}

	/** The 4 corners (block space, centred, half size {@code h}) of face {@code d}, in order around the face. */
	public static Vector3f[] faceCorners(Direction d, float h) {
		final Vector3f n = new Vector3f(d.getStepX(), d.getStepY(), d.getStepZ());
		final Vector3f u, v;
		switch (d.getAxis()) {
			case X -> {
				u = new Vector3f(0, 1, 0);
				v = new Vector3f(0, 0, 1);
			}
			case Y -> {
				u = new Vector3f(1, 0, 0);
				v = new Vector3f(0, 0, 1);
			}
			default -> {
				u = new Vector3f(1, 0, 0);
				v = new Vector3f(0, 1, 0);
			}
		}
		final Vector3f c = n.mul(h);
		return new Vector3f[] { corner(c, u, v, -h, -h), corner(c, u, v, h, -h), corner(c, u, v, h, h), corner(c, u, v, -h, h) };
	}

	private static Vector3f corner(Vector3f c, Vector3f u, Vector3f v, float a, float b) {
		return new Vector3f(c).fma(a, u).fma(b, v);
	}

	public static int modeColor(int mode, boolean hovered) {
		final int rgb = switch (mode) {
			case ISideConfigTile.INPUT -> 0x3070FF;
			case ISideConfigTile.OUTPUT -> 0xFF9020;
			case ISideConfigTile.BOTH -> 0x30D040;
			default -> 0xFFFFFF;
		};
		final int alpha;
		if (mode == ISideConfigTile.NONE)
			alpha = hovered ? 0x50 : 0;
		else
			alpha = hovered ? 0xA8 : 0x78;
		return alpha << 24 | rgb;
	}

	// ---- rendering --------------------------------------------------------------------------------------------

	@Override
	public Class<State> getRenderStateClass() {
		return State.class;
	}

	@Override
	protected void renderToTexture(State state, PoseStack poseStack, SubmitNodeCollector collector) {
		final Minecraft mc = Minecraft.getInstance();
		mc.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
		// the PIP pose is y-down with z flipped; rotating 180 deg around X gives x right / y up / z towards the viewer
		poseStack.rotateDegrees(Axis.XP, 180.0F);
		poseStack.rotate(viewRotation(state.yaw(), state.pitch()));

		poseStack.pushPose();
		poseStack.translate(-0.5F, -0.5F, -0.5F);
		if (this.resolver == null)
			this.resolver = new BlockModelResolver(mc.getModelManager());
		this.resolver.update(this.blockModel, state.blockState(), DISPLAY_CONTEXT);
		this.blockModel.submit(poseStack, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();

		final Quaternionf rot = viewRotation(state.yaw(), state.pitch());
		collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, buffer) -> {
			for (final Direction d : Direction.values()) {
				// only faces turned towards the viewer (the quads aren't culled and don't write depth)
				final Vector3f n = rot.transform(new Vector3f(d.getStepX(), d.getStepY(), d.getStepZ()));
				if (n.z <= 0.001f)
					continue;
				final boolean hovered = state.hovered() == d.get3DDataValue();
				final int color = modeColor(state.mode(d), hovered);
				final Vector3f[] c = faceCorners(d, OVERLAY);
				if ((color >>> 24) != 0)
					quad(buffer, pose, color, c[0], c[1], c[2], c[3]);
				if (hovered)
					border(buffer, pose, c, 0xD0FFFFFF);
			}
		});
	}

	/** Four strips along the edges of the face given by its corners. */
	private static void border(VertexConsumer buffer, PoseStack.Pose pose, Vector3f[] c, int color) {
		final float t = BORDER / (2 * OVERLAY); // fraction of the edge length
		final Vector3f eu = new Vector3f(c[1]).sub(c[0]).mul(t); // step along u
		final Vector3f ev = new Vector3f(c[3]).sub(c[0]).mul(t); // step along v
		// bottom (v-) and top (v+) strips over the full width
		quad(buffer, pose, color, c[0], c[1], new Vector3f(c[1]).add(ev), new Vector3f(c[0]).add(ev));
		quad(buffer, pose, color, new Vector3f(c[3]).sub(ev), new Vector3f(c[2]).sub(ev), c[2], c[3]);
		// left (u-) and right (u+) strips between them
		quad(buffer, pose, color, new Vector3f(c[0]).add(ev), new Vector3f(c[0]).add(ev).add(eu), new Vector3f(c[3]).sub(ev).add(eu), new Vector3f(c[3]).sub(ev));
		quad(buffer, pose, color, new Vector3f(c[1]).add(ev).sub(eu), new Vector3f(c[1]).add(ev), new Vector3f(c[2]).sub(ev), new Vector3f(c[2]).sub(ev).sub(eu));
	}

	private static void quad(VertexConsumer buffer, PoseStack.Pose pose, int color, Vector3f a, Vector3f b, Vector3f c, Vector3f d) {
		buffer.addVertex(pose, a.x, a.y, a.z).setColor(color);
		buffer.addVertex(pose, b.x, b.y, b.z).setColor(color);
		buffer.addVertex(pose, c.x, c.y, c.z).setColor(color);
		buffer.addVertex(pose, d.x, d.y, d.z).setColor(color);
	}

	@Override
	protected float getTranslateY(int height, int guiScale) {
		return height / 2.0F; // origin at the centre of the view
	}

	@Override
	protected String getTextureLabel() {
		return "routerreborn side config";
	}
}
