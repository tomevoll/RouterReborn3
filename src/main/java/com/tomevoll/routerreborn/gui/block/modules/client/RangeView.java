package com.tomevoll.routerreborn.gui.block.modules.client;

import com.tomevoll.routerreborn.gui.block.modules.IGuiRangeSelectTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRange;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;

public class RangeView extends ModuleView {
	private final ModuleRange	m;
	private GuiCheckbox			checkShowRange;
	private GuiCheckbox			checkDestroyFluid;
	private int[]				lastSeen;

	public RangeView(ModuleRange module) {
		super(module);
		this.m = module;
	}

	private int clampRange(int v) {
		return Math.max(-2, Math.min(this.m.maxRange.get(), v));
	}

	private void rangeButtons(Synced<Integer> value, int x) {
		this.add(new FlatButton(0, 0, 10, 10, 4, 0, "", b -> value.set(this.clampRange(value.get() + 1))), x, 42);
		this.add(new FlatButton(0, 0, 10, 10, 5, 0, "", b -> value.set(this.clampRange(value.get() - 1))), x, 62);
	}

	@Override
	protected void init() {
		this.rangeButtons(this.m.rangeN, 11);
		this.rangeButtons(this.m.rangeS, 31);
		this.rangeButtons(this.m.rangeW, 51);
		this.rangeButtons(this.m.rangeE, 71);
		this.add(new FlatButton(0, 0, 10, 10, 4, 0, "", b -> this.m.offsetY.set(this.m.offsetY.get() + 1)), 158, 42);
		this.add(new FlatButton(0, 0, 10, 10, 5, 0, "", b -> this.m.offsetY.set(this.m.offsetY.get() - 1)), 158, 62);
		if (this.m.showRestart())
			this.add(new FlatButton(0, 0, 28, 10, -1, 1, "Restart", b -> this.m.sendAction(ModuleRange.ACTION_RESTART, 1)), 101, 52);
		this.checkShowRange = this.add(new GuiCheckbox(0, 0, 10, 10, "Show range", b -> this.m.showRange.set(!this.m.showRange.get()), this.m.showRange.get()), 10, 76);
		this.checkDestroyFluid = this.m.showDestroyFluid()
				? this.add(new GuiCheckbox(0, 0, 10, 10, "Destroy fluid", b -> this.m.destroyFluid.set(!this.m.destroyFluid.get()), this.m.destroyFluid.get()), 113, 76)
				: null;
	}

	@Override
	public void tick() {
		// mirror the values into the client block entity so the range overlay follows the GUI right away
		// (only on change, so the defaults before the first sync never reach the tile)
		final IGuiRangeSelectTile t = this.m.getTile();
		final int[] now = { this.m.rangeN.get(), this.m.rangeS.get(), this.m.rangeW.get(), this.m.rangeE.get(), this.m.offsetY.get(),
				this.m.showRange.get() ? 1 : 0 };
		if (this.lastSeen != null) {
			final Direction[] dirs = { Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST };
			for (int i = 0; i < 4; i++)
				if (now[i] != this.lastSeen[i])
					t.setRange(dirs[i], now[i]);
			if (now[4] != this.lastSeen[4])
				t.setOffsetY(now[4]);
			if (now[5] != this.lastSeen[5])
				t.setShowRange(now[5] == 1);
		}
		this.lastSeen = now;
	}

	private void centered(GuiGraphicsExtractor g, int value, int centerX, int y) {
		final String s = "" + value;
		g.text(this.font(), s, centerX - this.font().width(s) / 2, y, GuiDraw.TEXT, false);
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		this.checkShowRange.setChecked(this.m.showRange.get());
		if (this.checkDestroyFluid != null)
			this.checkDestroyFluid.setChecked(this.m.destroyFluid.get());

		g.text(this.font(), "Range Select", 11, 22, GuiDraw.TEXT, false);
		g.text(this.font(), "N", 13, 33, GuiDraw.TEXT, false);
		this.centered(g, this.m.rangeN.get(), 17, 53);
		g.text(this.font(), "S", 33, 33, GuiDraw.TEXT, false);
		this.centered(g, this.m.rangeS.get(), 37, 53);
		g.text(this.font(), "W", 53, 33, GuiDraw.TEXT, false);
		this.centered(g, this.m.rangeW.get(), 57, 53);
		g.text(this.font(), "E", 73, 33, GuiDraw.TEXT, false);
		this.centered(g, this.m.rangeE.get(), 77, 53);
		g.text(this.font(), "Level offset", 108, 33, GuiDraw.TEXT, false);
		this.centered(g, this.m.offsetY.get(), 164, 53);
	}
}
