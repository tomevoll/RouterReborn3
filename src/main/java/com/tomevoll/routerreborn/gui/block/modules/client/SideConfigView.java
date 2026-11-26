package com.tomevoll.routerreborn.gui.block.modules.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.tomevoll.routerreborn.gui.block.modules.ISideConfigTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleSideConfig;
import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;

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
 * EnderIO-style side configuration: the machine is drawn in 3D ({@link SideConfigBlockRenderer}); drag to rotate,
 * hover a face for its mode, left click cycles it forwards, right click backwards.
 */
public class SideConfigView extends ModuleView {
	private static final int		VIEW_X		= 40;
	private static final int		VIEW_Y		= 25;
	private static final int		VIEW_SIZE	= 96;
	private static final int		LEGEND_Y	= VIEW_Y + VIEW_SIZE + 4;
	private static final int		CHECK_Y		= LEGEND_Y + 14;
	private static final String[]	MODE_KEYS	= { "none", "input", "output", "both" };

	private final ModuleSideConfig	m;
	// kept in the view (not the widget) so the orientation survives a screen re-init / resize
	private float					yaw			= Float.NaN;
	private float					pitch		= 25.0F;
	private GuiCheckbox				autoInput;
	private GuiCheckbox				autoOutput;

	public SideConfigView(ModuleSideConfig module) {
		super(module);
		this.m = module;
	}

	@Override
	protected void init() {
		if (Float.isNaN(this.yaw))
			this.resetOrientation();
		this.add(new BlockView(), VIEW_X, VIEW_Y);
		this.autoInput = this.add(new GuiCheckbox(0, 0, 70, 10, tr("auto_input").getString(), b -> this.m.autoInput.set(b.selected), this.m.autoInput.get()),
				14, CHECK_Y);
		this.autoOutput = this.add(new GuiCheckbox(0, 0, 70, 10, tr("auto_output").getString(), b -> this.m.autoOutput.set(b.selected), this.m.autoOutput.get()),
				96, CHECK_Y);
	}

	/** Looking at the machine's front from slightly above and to the right. */
	private void resetOrientation() {
		final BlockState state = this.m.getBlockState();
		Direction front = state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(null);
		if (front == null) {
			front = state.getOptionalValue(BlockStateProperties.FACING).orElse(Direction.SOUTH);
			if (front.getAxis() == Direction.Axis.Y)
				front = Direction.SOUTH;
		}
		// yaw that turns the front normal towards the viewer (+z), then 30 deg further so the viewer stands right of it
		final float frontAngle = (float) Math.toDegrees(Math.atan2(front.getStepX(), front.getStepZ()));
		this.yaw = -frontAngle - 30.0F;
		this.pitch = 25.0F;
	}

	@Override
	public void tick() {
		if (this.autoInput != null)
			this.autoInput.setChecked(this.m.autoInput.get());
		if (this.autoOutput != null)
			this.autoOutput.setChecked(this.m.autoOutput.get());
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		GuiDraw.border3D(g, VIEW_X - 1, VIEW_Y - 1, VIEW_SIZE + 2, VIEW_SIZE + 2, true, false);
	}

	@Override
	public void drawForeground(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		// legend: a swatch per mode, centred under the view
		final var font = this.font();
		final int gap = 6;
		int total = -gap;
		for (final String key : MODE_KEYS)
			total += 9 + font.width(tr("mode." + key)) + gap;
		int x = (176 - total) / 2;
		for (int mode = 0; mode < MODE_KEYS.length; mode++) {
			final Component label = tr("mode." + MODE_KEYS[mode]);
			final int color = mode == ISideConfigTile.NONE ? 0xFFC6C6C6 : 0xFF000000 | SideConfigBlockRenderer.modeColor(mode, false);
			g.fill(x, LEGEND_Y, x + 7, LEGEND_Y + 7, 0xFF555555);
			g.fill(x + 1, LEGEND_Y + 1, x + 6, LEGEND_Y + 6, color);
			g.text(font, label, x + 9, LEGEND_Y, GuiDraw.TEXT, false);
			x += 9 + font.width(label) + gap;
		}
	}

	private static Component tr(String key) {
		return Component.translatable("gui.routerreborn.sideconfig." + key);
	}

	private int packedModes() {
		int modes = 0;
		for (final Direction d : Direction.values())
			modes |= (this.m.getMode(d) & 3) << (d.get3DDataValue() * 2);
		return modes;
	}

	/** GUI pixels per block: the cube's diagonal (sqrt 3) fits inside the view. */
	private static float scale() {
		return VIEW_SIZE / 1.9F;
	}

	/** The 3D area: rendering, picking and mouse input. */
	private class BlockView extends AbstractWidget {
		private static final double	CLICK_SLOP	= 3.0;
		private double				dragDistance;
		private boolean				leftDown;

		BlockView() {
			super(0, 0, VIEW_SIZE, VIEW_SIZE, Component.translatable("gui.routerreborn.module.sideconfig"));
		}

		private float cx() {
			return this.getX() + this.getWidth() / 2.0F;
		}

		private float cy() {
			return this.getY() + this.getHeight() / 2.0F;
		}

		/**
		 * The face under the mouse: rotate the 6 faces like the renderer does, keep those facing the viewer and return the
		 * nearest one whose projected quad contains the point.
		 */
		private @Nullable Direction pick(double mx, double my) {
			if (!this.isMouseOver(mx, my))
				return null;
			final Quaternionf rot = SideConfigBlockRenderer.viewRotation(SideConfigView.this.yaw, SideConfigView.this.pitch);
			final float s = scale();
			Direction best = null;
			float bestDepth = -Float.MAX_VALUE;
			for (final Direction d : Direction.values()) {
				final Vector3f n = rot.transform(new Vector3f(d.getStepX(), d.getStepY(), d.getStepZ()));
				if (n.z <= 0.001f)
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

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
			final Direction hovered = this.leftDown && this.dragDistance > CLICK_SLOP ? null : this.pick(mouseX, mouseY);
			final int x0 = this.getX(), y0 = this.getY();
			g.getRenderState().addPicturesInPictureState(new SideConfigBlockRenderer.State(SideConfigView.this.m.getBlockState(), SideConfigView.this.yaw,
					SideConfigView.this.pitch, SideConfigView.this.packedModes(), hovered == null ? -1 : hovered.get3DDataValue(), x0, y0,
					x0 + this.getWidth(), y0 + this.getHeight(), scale(), null));
			if (hovered != null) {
				final Component dir = tr("dir." + hovered.getSerializedName());
				final Component mode = tr("mode." + MODE_KEYS[SideConfigView.this.m.getMode(hovered) & 3]);
				g.setTooltipForNextFrame(SideConfigView.this.font(), Component.translatable("gui.routerreborn.sideconfig.face", dir, mode), mouseX, mouseY);
			}
		}

		@Override
		protected boolean isValidClickButton(MouseButtonInfo info) {
			return info.button() == InputConstants.MOUSE_BUTTON_LEFT || info.button() == InputConstants.MOUSE_BUTTON_RIGHT;
		}

		@Override
		public void playDownSound(SoundManager soundManager) {
			// played on an actual mode change instead (a press may turn into a drag)
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
				// the screen only forwards drag/release for the left button, so right click acts on press
				this.cycle(event.x(), event.y(), -1);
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
			SideConfigView.this.yaw = (SideConfigView.this.yaw + (float) dx * 2.0F) % 360.0F;
			SideConfigView.this.pitch = Math.clamp(SideConfigView.this.pitch + (float) dy * 2.0F, -90.0F, 90.0F);
		}

		@Override
		public void onRelease(MouseButtonEvent event) {
			if (this.leftDown && this.dragDistance <= CLICK_SLOP)
				this.cycle(event.x(), event.y(), 1);
			this.leftDown = false;
			this.dragDistance = 0;
		}

		private void cycle(double mx, double my, int step) {
			final Direction d = this.pick(mx, my);
			if (d == null)
				return;
			SideConfigView.this.m.cycle(d, step);
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {
			this.defaultButtonNarrationText(output);
		}
	}
}
