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
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * EnderIO-style side configuration with the player inventory below:
 * <ul>
 * <li>left: the machine in 3D with its six neighbours as translucent ghosts ({@link SideConfigBlockRenderer}); drag to
 * rotate, left click selects a face, right click cycles its mode (shift: backwards),</li>
 * <li>middle: the selected face's name, four colour-coded mode buttons, its filter options, auto input / output,</li>
 * <li>right: the selected face's 3x3 ghost filter grid (only for faces that accept input).</li>
 * </ul>
 */
public class SideConfigView extends ModuleView {
	private static final int		VIEW_X		= 7;
	private static final int		VIEW_Y		= 23;
	private static final int		VIEW_SIZE	= 56;
	/** Middle column. */
	private static final int		COL_X		= 65;
	private static final String[]	MODE_KEYS	= { "none", "input", "output", "both" };

	private final ModuleSideConfig	m;
	// kept in the view (not the widget) so the orientation survives a screen re-init / resize
	private float					yaw			= Float.NaN;
	private float					pitch		= 25.0F;
	private GuiCheckbox				auto;
	private GuiCheckbox				whitelist;
	private GuiCheckbox				matchComponents;
	private GhostGrid				ghostGrid;
	private final ModeButton[]		modeButtons	= new ModeButton[4];

	public SideConfigView(ModuleSideConfig module) {
		super(module);
		this.m = module;
	}

	@Override
	protected void init() {
		if (Float.isNaN(this.yaw))
			this.resetOrientation();
		this.add(new BlockView(), VIEW_X, VIEW_Y);
		for (int mode = 0; mode < 4; mode++)
			this.modeButtons[mode] = this.add(new ModeButton(mode), COL_X + mode * 11, 33);
		this.whitelist = this.add(new GuiCheckbox(0, 0, 48, 9, tr("whitelist").getString(),
				b -> this.m.setFilterOption(this.m.whitelist, this.m.getSelectedFace(), b.selected), false), COL_X, 46);
		this.matchComponents = this.add(new GuiCheckbox(0, 0, 48, 9, tr("match_components").getString(),
				b -> this.m.setFilterOption(this.m.matchComponents, this.m.getSelectedFace(), b.selected), false), COL_X, 55);
		// automation of the selected face; the label says what it does for that face's mode
		this.auto = this.add(new GuiCheckbox(0, 0, 48, 9, tr("auto_pull").getString(), b -> this.m.setAuto(this.m.getSelectedFace(), b.selected), false), COL_X, 66);
		this.ghostGrid = this.add(new GhostGrid(), ModuleSideConfig.GRID_X - 1, ModuleSideConfig.GRID_Y - 1);
		this.syncWidgets();
	}

	/** The machine's front, if its block state has a facing. */
	private @Nullable Direction front() {
		final BlockState state = this.m.getBlockState();
		final Direction f = state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING)
				.orElse(state.getOptionalValue(BlockStateProperties.FACING).orElse(null));
		return f;
	}

	/** Looking at the machine's front from slightly above and to the right. */
	private void resetOrientation() {
		Direction front = this.front();
		if (front == null || front.getAxis() == Direction.Axis.Y)
			front = Direction.SOUTH;
		// yaw that turns the front normal towards the viewer (+z), then 30 deg further so the viewer stands right of it
		final float frontAngle = (float) Math.toDegrees(Math.atan2(front.getStepX(), front.getStepZ()));
		this.yaw = -frontAngle - 30.0F;
		this.pitch = 25.0F;
	}

	@Override
	public void tick() {
		this.syncWidgets();
	}

	/** Checkbox states from the synced values, visibility / activity from the selection. */
	private void syncWidgets() {
		if (this.auto == null)
			return;
		final int face = this.m.getSelectedFace();
		final int mode = face < 0 ? ISideConfigTile.NONE : this.m.getMode(Direction.from3DDataValue(face));
		this.auto.visible = mode != ISideConfigTile.NONE;
		if (this.auto.visible) {
			this.auto.setChecked(this.m.getAuto(face));
			this.auto.setMessageString(tr(mode == ISideConfigTile.INPUT ? "auto_pull" : mode == ISideConfigTile.OUTPUT ? "auto_push" : "auto_both").getString());
		}
		final boolean filter = this.m.isFilterShown(face);
		this.whitelist.visible = filter;
		this.matchComponents.visible = filter;
		this.ghostGrid.visible = filter;
		if (filter) {
			this.whitelist.setChecked(this.m.getFilterOption(this.m.whitelist, face));
			this.matchComponents.setChecked(this.m.getFilterOption(this.m.matchComponents, face));
		}
		for (final ModeButton b : this.modeButtons)
			b.active = face >= 0;
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		// called every frame while the tab is shown: keeps visibility right even right after a tab switch
		this.syncWidgets();
		g.fill(VIEW_X, VIEW_Y, VIEW_X + VIEW_SIZE, VIEW_Y + VIEW_SIZE, 0xFF000000); // black backdrop behind the 3D view
		GuiDraw.border3D(g, VIEW_X - 1, VIEW_Y - 1, VIEW_SIZE + 2, VIEW_SIZE + 2, true, false);
	}

	@Override
	public void drawForeground(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		final var font = this.font();
		final Direction sel = this.m.getSelectedDirection();
		final Component title = sel == null ? tr("no_face") : this.faceName(sel);
		small(g, title, COL_X, 24, 0.75F, GuiDraw.TEXT);
		if (sel == null || this.m.isFilterShown(sel.get3DDataValue()) || !this.m.hasFilters())
			return;
		// grid area: explain why there is no filter
		final int x = ModuleSideConfig.GRID_X - 1, y = ModuleSideConfig.GRID_Y + 18;
		int line = 0;
		for (final FormattedCharSequence seq : font.split(tr("no_filter"), (int) (54 / 0.7F)))
			small(g, seq, x, y + line++ * 7, 0.7F, 0xFF707070);
	}

	private void small(GuiGraphicsExtractor g, Component text, int x, int y, float scale, int color) {
		this.small(g, text.getVisualOrderText(), x, y, scale, color);
	}

	private void small(GuiGraphicsExtractor g, FormattedCharSequence text, int x, int y, float scale, int color) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(scale, scale);
		g.text(this.font(), text, 0, 0, color, false);
		g.pose().popMatrix();
	}

	private Component faceName(Direction d) {
		final Component name = tr("dir." + d.getSerializedName());
		return d == this.front() ? Component.translatable("gui.routerreborn.sideconfig.front", name) : name;
	}

	private static Component tr(String key) {
		return Component.translatable("gui.routerreborn.sideconfig." + key);
	}

	private static Component modeName(int mode) {
		return tr("mode." + MODE_KEYS[mode & 3]);
	}

	private int packedModes() {
		int modes = 0;
		for (final Direction d : Direction.values())
			modes |= (this.m.getMode(d) & 3) << (d.get3DDataValue() * 2);
		return modes;
	}

	/** GUI pixels per block: the 3x3x3 cross of machine + neighbours (radius ~1.66 blocks) fits inside the view. */
	private static float scale() {
		return VIEW_SIZE / 3.4F;
	}

	private static void click() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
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
		 * The machine face under the mouse (neighbours are never picked): rotate the 6 faces like the renderer does, keep
		 * those facing the viewer and return the nearest one whose projected quad contains the point.
		 */
		private @Nullable Direction pick(double mx, double my) {
			if (!this.isMouseOver(mx, my))
				return null;
			final Quaternionf rot = SideConfigBlockRenderer.viewRotation(SideConfigView.this.yaw, SideConfigView.this.pitch);
			final float s = scale();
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

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
			final ModuleSideConfig m = SideConfigView.this.m;
			final Direction hovered = this.leftDown && this.dragDistance > CLICK_SLOP ? null : this.pick(mouseX, mouseY);
			final BlockState[] neighbours = new BlockState[6];
			for (final Direction d : Direction.values())
				neighbours[d.get3DDataValue()] = m.getNeighbour(d);
			final int x0 = this.getX(), y0 = this.getY();
			g.getRenderState().addPicturesInPictureState(new SideConfigBlockRenderer.State(m.getBlockState(), neighbours, SideConfigView.this.yaw,
					SideConfigView.this.pitch, SideConfigView.this.packedModes(), hovered == null ? -1 : hovered.get3DDataValue(), m.getSelectedFace(), x0, y0,
					x0 + this.getWidth(), y0 + this.getHeight(), scale(), null));
			if (hovered != null)
				g.setTooltipForNextFrame(SideConfigView.this.font(),
						Component.translatable("gui.routerreborn.sideconfig.face", SideConfigView.this.faceName(hovered), modeName(m.getMode(hovered))), mouseX,
						mouseY);
		}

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
				if (d != null) {
					SideConfigView.this.m.cycle(d, event.hasShiftDown() ? -1 : 1);
					click();
				}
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
			if (this.leftDown && this.dragDistance <= CLICK_SLOP) {
				// a click (not a drag): select the face under the mouse, or clear the selection on empty space
				final Direction d = this.pick(event.x(), event.y());
				if (d != SideConfigView.this.m.getSelectedDirection()) {
					SideConfigView.this.m.select(d);
					SideConfigView.this.syncWidgets();
					click();
				}
			}
			this.leftDown = false;
			this.dragDistance = 0;
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {
			this.defaultButtonNarrationText(output);
		}
	}

	/** Small colour-coded square setting the selected face's mode. */
	private class ModeButton extends AbstractWidget {
		private final int mode;

		ModeButton(int mode) {
			super(0, 0, 10, 10, modeName(mode));
			this.mode = mode;
			this.setTooltip(Tooltip.create(modeName(mode)));
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
			final Direction sel = SideConfigView.this.m.getSelectedDirection();
			final boolean current = sel != null && SideConfigView.this.m.getMode(sel) == this.mode;
			final int x = this.getX(), y = this.getY(), w = this.getWidth(), h = this.getHeight();
			final int rgb = this.mode == ISideConfigTile.NONE ? 0xC6C6C6 : SideConfigBlockRenderer.modeRgb(this.mode);
			g.fill(x, y, x + w, y + h, current ? 0xFFFFFFFF : this.isHovered() && this.active ? 0xFF202020 : 0xFF555555);
			g.fill(x + 1, y + 1, x + w - 1, y + h - 1, (this.active ? 0xFF000000 : 0x60000000) | rgb);
			if (this.mode == ISideConfigTile.NONE) // a small cross for "none"
				for (int i = 2; i < w - 2; i++) {
					g.fill(x + i, y + i, x + i + 1, y + i + 1, 0xFF707070);
					g.fill(x + w - 1 - i, y + i, x + w - i, y + i + 1, 0xFF707070);
				}
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			final Direction sel = SideConfigView.this.m.getSelectedDirection();
			if (sel != null) {
				SideConfigView.this.m.setMode(sel, this.mode);
				SideConfigView.this.syncWidgets();
			}
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {
			this.defaultButtonNarrationText(output);
		}
	}

	/**
	 * Invisible widget over the selected face's ghost slots: it takes the clicks before the container does, so items are
	 * never moved. Left click copies the carried item into the slot (empty hand clears it), right click clears it.
	 */
	private class GhostGrid extends AbstractWidget {
		GhostGrid() {
			super(0, 0, 54, 54, Component.empty());
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
			// the slots themselves are drawn by the screen
		}

		@Override
		protected boolean isValidClickButton(MouseButtonInfo info) {
			return info.button() == InputConstants.MOUSE_BUTTON_LEFT || info.button() == InputConstants.MOUSE_BUTTON_RIGHT;
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			final int col = (int) ((event.x() - this.getX()) / 18), row = (int) ((event.y() - this.getY()) / 18);
			if (col < 0 || col > 2 || row < 0 || row > 2)
				return;
			final boolean clear = event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
			SideConfigView.this.m.sendAction(ModuleSideConfig.ACTION_GHOST, row * 3 + col | (clear ? ModuleSideConfig.GHOST_CLEAR : 0));
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {
		}
	}
}
