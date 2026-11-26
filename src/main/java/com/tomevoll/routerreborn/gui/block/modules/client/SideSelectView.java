package com.tomevoll.routerreborn.gui.block.modules.client;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.widget.FlatButton;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;

/** Base for tabs with the six coloured side buttons in a framed box on the right (eject, router in/out side). */
public abstract class SideSelectView extends ModuleView {
	protected final FlatButton[] sideButtons = new FlatButton[6];

	protected SideSelectView(GuiModule module) {
		super(module);
	}

	/** Adds the six side buttons; indexed by {@link Direction#get3DDataValue()}. */
	protected void addSideButtons(Consumer<Direction> onClick) {
		this.sideButton(Direction.UP, 130, 29, "Top", onClick, 1f, 1f, 1f);
		this.sideButton(Direction.DOWN, 130, 61, "Bottom", onClick, 1f, 1f, 1f);
		this.sideButton(Direction.SOUTH, 130, 45, "South", onClick, 0.2f, 0.2f, 0.6f);
		this.sideButton(Direction.NORTH, 146, 61, "North", onClick, 0.2f, 0.6f, 0.2f);
		this.sideButton(Direction.WEST, 114, 45, "West", onClick, 0.6f, 0.2f, 0.2f);
		this.sideButton(Direction.EAST, 146, 45, "East", onClick, 0.6f, 0.6f, 0.2f);
	}

	private void sideButton(Direction d, int x, int y, String title, Consumer<Direction> onClick, float r, float g, float b) {
		final FlatButton btn = this.add(new FlatButton(0, 0, 15, 15, 2, 0, title, button -> onClick.accept(d)), x, y);
		btn.setColor(r, g, b, 1f);
		this.sideButtons[d.get3DDataValue()] = btn;
	}

	/** Highlight the selected side (none when null) and enable/disable all side buttons. */
	protected void updateSideButtons(@Nullable Direction selected, boolean enabled) {
		for (int i = 0; i < 6; i++) {
			this.sideButtons[i].selected = selected != null && selected.get3DDataValue() == i;
			this.sideButtons[i].setEnabled(enabled);
		}
	}

	/** The framed box behind the side buttons. */
	protected static void drawFrame(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
		g.fill(x1, y1, x2, y2, 0xFF7D8C9D);
		g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xFFA6A6A6);
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		drawFrame(g, 75, 27, 164, 78);
	}
}
