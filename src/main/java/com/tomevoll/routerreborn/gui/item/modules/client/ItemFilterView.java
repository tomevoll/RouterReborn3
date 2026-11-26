package com.tomevoll.routerreborn.gui.item.modules.client;

import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiFilter;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Blacklist checkbox of the item filter / void upgrade GUI. */
public class ItemFilterView extends ModuleView {
	protected static final int	FRAME	= 0xFF7D8C9D;
	protected static final int	FILL	= 0xFFA6A6A6;

	private final ItemGuiFilter	m;
	private GuiCheckbox			blacklist;

	public ItemFilterView(ItemGuiFilter module) {
		super(module);
		this.m = module;
	}

	@Override
	protected void init() {
		this.blacklist = this.add(new GuiCheckbox(0, 0, 10, 10, "BlackList", b -> this.m.blacklist.set(b.selected), this.m.blacklist.get()), 125, 46);
	}

	@Override
	public void tick() {
		this.blacklist.setChecked(this.m.blacklist.get());
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		GuiDraw.filledRect(g, 123, 44, 44, 10, FRAME, FILL);
	}
}
