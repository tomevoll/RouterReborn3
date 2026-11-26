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
import net.minecraft.client.renderer.block.model.BlockStateModelWrapper;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Picture-in-picture renderer for the side configuration view: the machine's block model rotated by yaw/pitch with a
 * translucent coloured overlay per face mode (brighter on the hovered face, white border on the selected face), and
 * the six neighbouring blocks as translucent "ghosts" around it.
 * <p>
 * The ghosts are drawn into two extra textures (neighbours behind the machine, neighbours in front of it) that are
 * blitted with reduced alpha below and above the machine's own texture, each in its own GUI layer. That gives real
 * translucency for every kind of block (plain models, block-entity-style special models, item model fallbacks) without
 * touching their render types. Only this renderer is registered; it drives the two ghost layers from {@link #prepare}.
 * <p>
 * View space (see {@link #viewRotation}): x right, y up, z towards the viewer, machine centred on the origin, 1 unit =
 * 1 block. {@link #project} maps that to GUI pixels exactly like the render does, so the CPU face picking in
 * {@link SideConfigView} matches what is drawn.
 */
public class SideConfigBlockRenderer extends PictureInPictureRenderer<SideConfigBlockRenderer.State> {
	private static final BlockDisplayContext	DISPLAY_CONTEXT	= BlockDisplayContext.create();
	private static final int					FULL_BRIGHT		= 15728880;
	/** Overlay cube half size: a hair bigger than the block so it sits in front of the faces (no z-fighting). */
	private static final float					OVERLAY			= 0.504f;
	private static final float					BORDER			= 0.09f;
	/** Opacity of the ghost neighbours. */
	private static final int					GHOST_ALPHA		= 0x78;

	private final BlockModelRenderState			blockModel		= new BlockModelRenderState();
	private @Nullable BlockModelResolver		resolver;
	private final GhostLayer					backGhosts		= new GhostLayer(false);
	private final GhostLayer					frontGhosts		= new GhostLayer(true);

	/**
	 * @param modes      2 bits per face, indexed by {@link Direction#get3DDataValue()}
	 * @param hovered    hovered face's 3D data value, or -1
	 * @param selected   selected face's 3D data value, or -1
	 * @param neighbours the six neighbouring block states by 3D data value (null / air = nothing)
	 * @param scale      GUI pixels per block
	 */
	public record State(BlockState blockState, @Nullable BlockState[] neighbours, float yaw, float pitch, int modes, int hovered, int selected, int x0, int y0,
			int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {
		public State(BlockState blockState, @Nullable BlockState[] neighbours, float yaw, float pitch, int modes, int hovered, int selected, int x0, int y0,
				int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea) {
			this(blockState, neighbours, yaw, pitch, modes, hovered, selected, x0, y0, x1, y1, scale, scissorArea,
					PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea));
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

	/** Face normal in view space. */
	public static Vector3f viewNormal(Quaternionf rot, Direction d) {
		return rot.transform(new Vector3f(d.getStepX(), d.getStepY(), d.getStepZ()));
	}

	public static int modeRgb(int mode) {
		return switch (mode) {
			case ISideConfigTile.INPUT -> 0x3070FF;
			case ISideConfigTile.OUTPUT -> 0xFF9020;
			case ISideConfigTile.BOTH -> 0x30D040;
			default -> 0xFFFFFF;
		};
	}

	public static int modeColor(int mode, boolean hovered) {
		final int alpha;
		if (mode == ISideConfigTile.NONE)
			alpha = hovered ? 0x50 : 0;
		else
			alpha = hovered ? 0xA8 : 0x78;
		return alpha << 24 | modeRgb(mode);
	}

	// ---- rendering --------------------------------------------------------------------------------------------

	@Override
	public Class<State> getRenderStateClass() {
		return State.class;
	}

	@Override
	public void prepare(State state, GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, int guiScale) {
		// back ghosts, machine, front ghosts: each blit in its own layer so the GUI's per-layer sorting can't reorder them
		this.backGhosts.prepare(state, guiRenderState, featureRenderDispatcher, guiScale);
		guiRenderState.up();
		super.prepare(state, guiRenderState, featureRenderDispatcher, guiScale);
		guiRenderState.up();
		this.frontGhosts.prepare(state, guiRenderState, featureRenderDispatcher, guiScale);
	}

	@Override
	protected void renderToTexture(State state, PoseStack poseStack, SubmitNodeCollector collector) {
		final Minecraft mc = Minecraft.getInstance();
		mc.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
		// the PIP pose is y-down with z flipped; rotating 180 deg around X gives x right / y up / z towards the viewer
		poseStack.rotateDegrees(Axis.XP, 180.0F);
		final Quaternionf rot = viewRotation(state.yaw(), state.pitch());
		poseStack.rotate(rot);

		poseStack.pushPose();
		poseStack.translate(-0.5F, -0.5F, -0.5F);
		if (this.resolver == null)
			this.resolver = new BlockModelResolver(mc.getModelManager());
		this.resolver.update(this.blockModel, state.blockState(), DISPLAY_CONTEXT);
		this.blockModel.submit(poseStack, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();

		collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, buffer) -> {
			for (final Direction d : Direction.values()) {
				// only faces turned towards the viewer (the quads aren't culled and don't write depth)
				if (viewNormal(rot, d).z <= 0.001f)
					continue;
				final boolean hovered = state.hovered() == d.get3DDataValue();
				final int color = modeColor(state.mode(d), hovered);
				final Vector3f[] c = faceCorners(d, OVERLAY);
				if ((color >>> 24) != 0)
					quad(buffer, pose, color, c[0], c[1], c[2], c[3]);
				if (state.selected() == d.get3DDataValue())
					border(buffer, pose, c, 0xF0FFFFFF);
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

	@Override
	public void close() {
		super.close();
		this.backGhosts.close();
		this.frontGhosts.close();
	}

	// ---- ghost neighbours -------------------------------------------------------------------------------------

	/**
	 * Renders the neighbours on one side of the machine (towards the viewer or away from it) into its own texture and
	 * blits it with {@link #GHOST_ALPHA}. Not registered; driven by {@link SideConfigBlockRenderer#prepare}.
	 */
	private static final class GhostLayer extends PictureInPictureRenderer<State> {
		private final boolean					front;
		private final BlockModelRenderState		blockModel	= new BlockModelRenderState();
		private final ItemStackRenderState		itemModel	= new ItemStackRenderState();
		private @Nullable BlockModelResolver	resolver;
		/** Catches the blit the base class makes so it can be re-added with reduced alpha. */
		private final CaptureState				capture		= new CaptureState();

		GhostLayer(boolean front) {
			this.front = front;
		}

		@Override
		public Class<State> getRenderStateClass() {
			return State.class;
		}

		@Override
		protected void renderToTexture(State state, PoseStack poseStack, SubmitNodeCollector collector) {
			final Minecraft mc = Minecraft.getInstance();
			mc.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
			poseStack.rotateDegrees(Axis.XP, 180.0F);
			final Quaternionf rot = viewRotation(state.yaw(), state.pitch());
			poseStack.rotate(rot);
			final BlockState[] neighbours = state.neighbours();
			if (neighbours == null)
				return;
			for (final Direction d : Direction.values()) {
				final BlockState bs = neighbours[d.get3DDataValue()];
				if (bs == null || bs.isAir() || (viewNormal(rot, d).z > 0) != this.front)
					continue;
				poseStack.pushPose();
				poseStack.translate(d.getStepX() - 0.5F, d.getStepY() - 0.5F, d.getStepZ() - 0.5F);
				this.submitBlock(mc, bs, poseStack, collector);
				poseStack.popPose();
			}
		}

		private void submitBlock(Minecraft mc, BlockState bs, PoseStack poseStack, SubmitNodeCollector collector) {
			// blocks drawn only by a block entity renderer have an empty plain model: show their item instead
			if (bs.getRenderShape() == RenderShape.INVISIBLE && mc.getModelManager().getBlockModelSet().get(bs) instanceof BlockStateModelWrapper) {
				final ItemStack stack = new ItemStack(bs.getBlock().asItem());
				if (stack.isEmpty())
					return;
				mc.getItemModelResolver().updateForTopItem(this.itemModel, stack, ItemDisplayContext.NONE, mc.level, null, 0);
				this.itemModel.submit(poseStack, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
				return;
			}
			if (this.resolver == null)
				this.resolver = new BlockModelResolver(mc.getModelManager());
			this.resolver.update(this.blockModel, bs, DISPLAY_CONTEXT);
			this.blockModel.submit(poseStack, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
		}

		@Override
		protected void blitTexture(State state, GuiRenderState guiRenderState) {
			this.capture.blit = null;
			super.blitTexture(state, this.capture);
			final BlitRenderState b = this.capture.blit;
			if (b == null)
				return;
			// premultiplied-alpha pipeline: scale every channel by the opacity
			final int a = GHOST_ALPHA;
			guiRenderState.addBlitToCurrentLayer(new BlitRenderState(b.pipeline(), b.textureSetup(), b.pose(), b.x0(), b.y0(), b.x1(), b.y1(), b.u0(), b.u1(),
					b.v0(), b.v1(), a << 24 | a << 16 | a << 8 | a, b.scissorArea(), b.bounds()));
		}

		@Override
		protected float getTranslateY(int height, int guiScale) {
			return height / 2.0F;
		}

		@Override
		protected String getTextureLabel() {
			return this.front ? "routerreborn side config front ghosts" : "routerreborn side config back ghosts";
		}
	}

	private static final class CaptureState extends GuiRenderState {
		@Nullable BlitRenderState blit;

		@Override
		public void addBlitToCurrentLayer(BlitRenderState blitState) {
			this.blit = blitState;
		}
	}
}
