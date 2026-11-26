package com.tomevoll.routerreborn.gui.block.modules.client;

import java.util.List;
import java.util.Optional;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * A block drawn in 3D with its six neighbours as translucent ghosts ({@link SideConfigBlockRenderer}), with per-face
 * colour overlays. Left-drag rotates it; a left click (without dragging) and a right click on a face are reported to the
 * {@link Model}. Only the block's own faces can be picked, never the neighbours.
 * <p>
 * The orientation lives in an {@link Orientation} owned by the view, so it survives a screen re-init / resize.
 */
public class Block3DWidget extends AbstractWidget {
	private static final double	CLICK_SLOP	= 3.0;

	/** What the widget shows and how clicks are handled. */
	public interface Model {
		BlockState blockState();

		/** The block next to it on face {@code d} (air = nothing). */
		BlockState neighbour(Direction d);

		/** Overlay mode per face, 2 bits each by {@link Direction#get3DDataValue()} (see {@link SideConfigBlockRenderer#modeColor}). */
		int packedModes();

		/** Face with the white border, or -1. */
		int selectedFace();

		/** Tooltip lines for a hovered face (empty = none). */
		List<Component> tooltip(Direction face);

		/** Left click without dragging; {@code face} is null on empty space. Return true to play the click sound. */
		boolean leftClick(@Nullable Direction face);

		/** Right click on a face. Return true to play the click sound. */
		default boolean rightClick(Direction face, boolean shift) {
			return false;
		}
	}

	/** Yaw/pitch of the view, kept by the owning view. */
	public static final class Orientation {
		float	yaw		= Float.NaN;
		float	pitch	= 25.0F;

		/** Sets the default orientation once: looking at the block's front from slightly above and to the right. */
		public void initFor(BlockState state) {
			if (!Float.isNaN(this.yaw))
				return;
			Direction front = front(state);
			if (front == null || front.getAxis() == Direction.Axis.Y)
				front = Direction.SOUTH;
			// yaw that turns the front normal towards the viewer (+z), then 30 deg further so the viewer stands right of it
			final float frontAngle = (float) Math.toDegrees(Math.atan2(front.getStepX(), front.getStepZ()));
			this.yaw = -frontAngle - 30.0F;
			this.pitch = 25.0F;
		}
	}

	private final Model			model;
	private final Orientation	orientation;
	private double				dragDistance;
	private boolean				leftDown;

	public Block3DWidget(int size, Component title, Model model, Orientation orientation) {
		super(0, 0, size, size, title);
		this.model = model;
		this.orientation = orientation;
		orientation.initFor(model.blockState());
	}

	// ---- helpers for views ------------------------------------------------------------------------------------

	/** The block's front, if its state has a facing. */
	public static @Nullable Direction front(BlockState state) {
		return state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(state.getOptionalValue(BlockStateProperties.FACING).orElse(null));
	}

	/** "North", or "North (Front)" for the block's front face. */
	public static Component faceName(Direction d, BlockState state) {
		final Component name = Component.translatable("gui.routerreborn.sideconfig.dir." + d.getSerializedName());
		return d == front(state) ? Component.translatable("gui.routerreborn.sideconfig.front", name) : name;
	}

	/** Black backdrop and sunken frame behind a view at GUI-relative x/y; call from drawBackground. */
	public static void drawBackdrop(GuiGraphicsExtractor g, int x, int y, int size) {
		g.fill(x, y, x + size, y + size, 0xFF000000);
		GuiDraw.border3D(g, x - 1, y - 1, size + 2, size + 2, true, false);
	}

	public static void playClick() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}

	// ---- picking ----------------------------------------------------------------------------------------------

	/** GUI pixels per block: the 3x3x3 cross of block + neighbours (radius ~1.66 blocks) fits inside the view. */
	private float scale() {
		return this.getWidth() / 3.4F;
	}

	private float cx() {
		return this.getX() + this.getWidth() / 2.0F;
	}

	private float cy() {
		return this.getY() + this.getHeight() / 2.0F;
	}

	/**
	 * The block face under the mouse: rotate the 6 faces like the renderer does, keep those facing the viewer and return
	 * the nearest one whose projected quad contains the point.
	 */
	public @Nullable Direction pick(double mx, double my) {
		if (!this.isMouseOver(mx, my))
			return null;
		final Quaternionf rot = SideConfigBlockRenderer.viewRotation(this.orientation.yaw, this.orientation.pitch);
		final float s = this.scale();
		Direction best = null;
		float bestDepth = -Float.MAX_VALUE;
		for (final Direction d : Direction.values()) {
			if (SideConfigBlockRenderer.viewNormal(rot, d).z <= 0.001f)
				continue;
			final Vector3f[] corners = SideConfigBlockRenderer.faceCorners(d, 0.5f);
			final float[][] p = new float[4][];
			float depth = 0;
			for (int i = 0; i < 4; i++) {
				final Vector3f v = rot.transform(corners[i]);
				depth += v.z;
				p[i] = SideConfigBlockRenderer.project(v, this.cx(), this.cy(), s);
			}
			if (depth > bestDepth && insideQuad(p, (float) mx, (float) my)) {
				best = d;
				bestDepth = depth;
			}
		}
		return best;
	}

	/** Point in convex quad: same sign of the cross product on every edge. */
	private static boolean insideQuad(float[][] p, float x, float y) {
		boolean pos = false, neg = false;
		for (int i = 0; i < 4; i++) {
			final float[] a = p[i], b = p[(i + 1) % 4];
			final float cross = (b[0] - a[0]) * (y - a[1]) - (b[1] - a[1]) * (x - a[0]);
			if (cross > 0)
				pos = true;
			else if (cross < 0)
				neg = true;
		}
		return !(pos && neg);
	}

	// ---- rendering --------------------------------------------------------------------------------------------

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		final Direction hovered = this.leftDown && this.dragDistance > CLICK_SLOP ? null : this.pick(mouseX, mouseY);
		final BlockState[] neighbours = new BlockState[6];
		for (final Direction d : Direction.values())
			neighbours[d.get3DDataValue()] = this.model.neighbour(d);
		final int x0 = this.getX(), y0 = this.getY();
		g.getRenderState().addPicturesInPictureState(new SideConfigBlockRenderer.State(this.model.blockState(), neighbours, this.orientation.yaw,
				this.orientation.pitch, this.model.packedModes(), hovered == null ? -1 : hovered.get3DDataValue(), this.model.selectedFace(), x0, y0,
				x0 + this.getWidth(), y0 + this.getHeight(), this.scale(), null));
		if (hovered != null) {
			final List<Component> lines = this.model.tooltip(hovered);
			if (!lines.isEmpty())
				g.setTooltipForNextFrame(Minecraft.getInstance().font, lines, Optional.empty(), mouseX, mouseY);
		}
	}

	// ---- input ------------------------------------------------------------------------------------------------

	@Override
	protected boolean isValidClickButton(MouseButtonInfo info) {
		return info.button() == InputConstants.MOUSE_BUTTON_LEFT || info.button() == InputConstants.MOUSE_BUTTON_RIGHT;
	}

	@Override
	public void playDownSound(SoundManager soundManager) {
		// played on an actual change instead (a press may turn into a drag)
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
			// the screen only forwards drag/release for the left button, so right click acts on press
			final Direction d = this.pick(event.x(), event.y());
			if (d != null && this.model.rightClick(d, event.hasShiftDown()))
				playClick();
			return;
		}
		this.leftDown = true;
		this.dragDistance = 0;
	}

	@Override
	protected void onDrag(MouseButtonEvent event, double dx, double dy) {
		if (!this.leftDown)
			return;
		this.dragDistance += Math.abs(dx) + Math.abs(dy);
		if (this.dragDistance <= CLICK_SLOP)
			return;
		this.orientation.yaw = (this.orientation.yaw + (float) dx * 2.0F) % 360.0F;
		this.orientation.pitch = Math.clamp(this.orientation.pitch + (float) dy * 2.0F, -90.0F, 90.0F);
	}

	@Override
	public void onRelease(MouseButtonEvent event) {
		if (this.leftDown && this.dragDistance <= CLICK_SLOP && this.model.leftClick(this.pick(event.x(), event.y())))
			playClick();
		this.leftDown = false;
		this.dragDistance = 0;
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		this.defaultButtonNarrationText(output);
	}
}
