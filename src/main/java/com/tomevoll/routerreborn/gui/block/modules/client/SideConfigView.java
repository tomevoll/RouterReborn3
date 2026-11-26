package com.tomevoll.routerreborn.gui.block.modules.client;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.tomevoll.routerreborn.gui.block.modules.ISideConfigTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleSideConfig;
import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.state.BlockState;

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
	private final Block3DWidget.Orientation	orientation	= new Block3DWidget.Orientation();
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
		this.add(new Block3DWidget(VIEW_SIZE, this.m.getTitle(), new ViewModel(), this.orientation), VIEW_X, VIEW_Y);
		// only the modes this tab allows (machines: all four, router eject: None / Output)
		int bx = COL_X;
		for (int mode = 0; mode < 4; mode++)
			if (this.m.isModeAllowed(mode)) {
				this.modeButtons[mode] = this.add(new ModeButton(mode), bx, 33);
				bx += 11;
			}
		this.whitelist = this.add(new GuiCheckbox(0, 0, 48, 9, tr("whitelist").getString(),
				b -> this.m.setFilterOption(this.m.whitelist, this.m.getSelectedFace(), b.selected), false), COL_X, 46);
		this.matchComponents = this.add(new GuiCheckbox(0, 0, 48, 9, tr("match_components").getString(),
				b -> this.m.setFilterOption(this.m.matchComponents, this.m.getSelectedFace(), b.selected), false), COL_X, 55);
		// automation of the selected face; the label says what it does for that face's mode
		this.auto = this.add(new GuiCheckbox(0, 0, 48, 9, tr("auto_pull").getString(), b -> this.m.setAuto(this.m.getSelectedFace(), b.selected), false), COL_X, 66);
		this.ghostGrid = this.add(new GhostGrid(), ModuleSideConfig.GRID_X - 1, ModuleSideConfig.GRID_Y - 1);
		this.syncWidgets();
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
		this.auto.visible = mode != ISideConfigTile.NONE && this.m.showsAuto();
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
			if (b != null)
				b.active = face >= 0;
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		// called every frame while the tab is shown: keeps visibility right even right after a tab switch
		this.syncWidgets();
		Block3DWidget.drawBackdrop(g, VIEW_X, VIEW_Y, VIEW_SIZE); // black backdrop behind the 3D view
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
		for (final FormattedCharSequence seq : font.split(tr(this.m.isModeAllowed(ISideConfigTile.INPUT) ? "no_filter" : "no_filter_output"), (int) (54 / 0.7F)))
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
		return Block3DWidget.faceName(d, this.m.getBlockState());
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

	/** The 3D view: the machine; left click selects a face, right click cycles its mode (shift: backwards). */
	private class ViewModel implements Block3DWidget.Model {
		@Override
		public BlockState blockState() {
			return SideConfigView.this.m.getBlockState();
		}

		@Override
		public BlockState neighbour(Direction d) {
			return SideConfigView.this.m.getNeighbour(d);
		}

		@Override
		public int packedModes() {
			return SideConfigView.this.packedModes();
		}

		@Override
		public int selectedFace() {
			return SideConfigView.this.m.getSelectedFace();
		}

		@Override
		public List<Component> tooltip(Direction face) {
			return List.of(Component.translatable("gui.routerreborn.sideconfig.face", SideConfigView.this.faceName(face),
					modeName(SideConfigView.this.m.getMode(face))));
		}

		@Override
		public boolean leftClick(@Nullable Direction face) {
			// select the face under the mouse, or clear the selection on empty space
			if (face == SideConfigView.this.m.getSelectedDirection())
				return false;
			SideConfigView.this.m.select(face);
			SideConfigView.this.syncWidgets();
			return true;
		}

		@Override
		public boolean rightClick(Direction face, boolean shift) {
			SideConfigView.this.m.cycle(face, shift ? -1 : 1);
			return true;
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
