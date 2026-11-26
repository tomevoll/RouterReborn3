package com.tomevoll.routerreborn.gui.item.modules.client;

import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiAdvancedEject;
import com.tomevoll.routerreborn.gui.widget.FlatButton;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Target-face selector of the advanced eject/extract GUI: a little cube net plus a "default side" button. */
public class ItemAdvancedEjectView extends ModuleView {
	private final ItemGuiAdvancedEject	m;
	/** Indexed by side value: 0 down, 1 up, 2 north, 3 south, 4 west, 5 east, 6 default. */
	private final FlatButton[]			buttons	= new FlatButton[7];

	public ItemAdvancedEjectView(ItemGuiAdvancedEject module) {
		super(module);
		this.m = module;
	}

	private void button(int side, int x, int y, String title, float r, float g, float b) {
		final FlatButton btn = this.add(new FlatButton(0, 0, 16, 16, 2, 0, title, x2 -> this.m.side.set(side)), x, y);
		if (r >= 0)
			btn.setColor(r, g, b, 1f);
		this.buttons[side] = btn;
	}

	@Override
	protected void init() {
		final int left = 99, top = 3;
		this.button(0, left + 34, top + 34, "Bottom", -1, 0, 0);
		this.button(1, left + 34, top, "Top", -1, 0, 0);
		this.button(2, left + 51, top + 34, "North", 0.2f, 0.2f, 0.6f);
		this.button(3, left + 34, top + 17, "South", 0.2f, 0.6f, 0.2f);
		this.button(4, left + 17, top + 17, "West", 0.6f, 0.2f, 0.2f);
		this.button(5, left + 51, top + 17, "East", 0.6f, 0.6f, 0.2f);
		this.button(6, left, top + 17, "Default side", -1, 0, 0);
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		final int sel = this.m.side.get();
		for (int i = 0; i < this.buttons.length; i++)
			this.buttons[i].selected = i == sel;
		GuiDraw.filledRect(g, 98, 3, 69, 51, ItemFilterView.FRAME, ItemFilterView.FILL);
	}
}
