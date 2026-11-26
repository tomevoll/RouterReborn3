package com.tomevoll.routerreborn.gui.item.modules.client;

import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiAdvancedFilter;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Blacklist / use meta / use NBT checkboxes of the advanced item filter GUI. */
public class ItemAdvancedFilterView extends ModuleView {
	private final ItemGuiAdvancedFilter	m;
	private GuiCheckbox					blacklist;
	private GuiCheckbox					useMeta;
	private GuiCheckbox					useNbt;

	public ItemAdvancedFilterView(ItemGuiAdvancedFilter module) {
		super(module);
		this.m = module;
	}

	@Override
	protected void init() {
		this.blacklist = this.add(new GuiCheckbox(0, 0, 10, 10, "BlackList", b -> this.m.blacklist.set(b.selected), this.m.blacklist.get()), 126, 36);
		this.useMeta = this.add(new GuiCheckbox(0, 0, 10, 10, "Use Meta", b -> this.m.useMeta.set(b.selected), this.m.useMeta.get()), 82, 36);
		this.useNbt = this.add(new GuiCheckbox(0, 0, 10, 10, "Use NBT", b -> this.m.useNbt.set(b.selected), this.m.useNbt.get()), 82, 46);
	}

	@Override
	public void tick() {
		this.blacklist.setChecked(this.m.blacklist.get());
		this.useMeta.setChecked(this.m.useMeta.get());
		this.useNbt.setChecked(this.m.useNbt.get());
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		GuiDraw.filledRect(g, 80, 34, 87, 20, ItemFilterView.FRAME, ItemFilterView.FILL);
	}
}
