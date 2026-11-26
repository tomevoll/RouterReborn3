package com.tomevoll.routerreborn.gui.block.modules.client;

import static com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilter.VAL_BLACKLIST;
import static com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilter.VAL_CONNECTOR;
import static com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilter.VAL_KEEPSTOCK;
import static com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilter.VAL_META;
import static com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilter.VAL_OREDICT;

import com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilter;
import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class ItemFilterView extends ModuleView {
	private final ModuleItemFilter	m;
	private GuiCheckbox				btnWhitelist;
	private GuiCheckbox				btnMetadata;
	private GuiCheckbox				btnOreDict;
	private GuiCheckbox				btnItemFilter;
	private GuiCheckbox				btnKeepStock;

	public ItemFilterView(ModuleItemFilter module) {
		super(module);
		this.m = module;
	}

	private void toggle(int id) {
		this.m.set(id, this.m.get(id) == 1 ? 0 : 1);
	}

	@Override
	protected void init() {
		this.btnWhitelist = this.add(new GuiCheckbox(0, 0, 10, 10, "BlackList", b -> {
			if (this.m.get(VAL_OREDICT) != 1 && (!this.m.hasKeepInStock() || this.m.get(VAL_KEEPSTOCK) != 1))
				this.toggle(VAL_BLACKLIST);
		}, this.m.get(VAL_BLACKLIST) == 0), 125, 31);
		this.btnMetadata = this.add(new GuiCheckbox(0, 0, 10, 10, "Use Meta", b -> this.toggle(VAL_META), this.m.get(VAL_META) == 1), 79, 31);
		this.btnOreDict = this.add(new GuiCheckbox(0, 0, 10, 10, "Ore Dict", b -> this.toggle(VAL_OREDICT), this.m.get(VAL_OREDICT) == 1), 79, 41);
		this.btnItemFilter = this.add(new GuiCheckbox(0, 0, 10, 10, "Item Filter", b -> this.toggle(VAL_KEEPSTOCK), this.m.get(VAL_KEEPSTOCK) == 0), 11, 31);
		this.btnKeepStock = this.m.hasKeepInStock()
				? this.add(new GuiCheckbox(0, 0, 10, 10, "Keep in stock", b -> this.toggle(VAL_KEEPSTOCK), this.m.get(VAL_KEEPSTOCK) == 1), 11, 41)
				: null;
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		final boolean keep = this.m.hasKeepInStock();
		this.btnWhitelist.setChecked(this.m.get(VAL_BLACKLIST) == 0);
		this.btnMetadata.setChecked(this.m.get(VAL_META) == 1);
		this.btnOreDict.setChecked(this.m.get(VAL_OREDICT) == 1);
		this.btnItemFilter.setChecked(!keep || this.m.get(VAL_KEEPSTOCK) == 0);
		if (this.btnKeepStock != null) {
			this.btnKeepStock.setChecked(this.m.get(VAL_KEEPSTOCK) == 1);
			this.btnKeepStock.setEnabled(this.m.get(VAL_CONNECTOR) != TileConduit.CONNECTOR_INPUT);
		}
		this.btnWhitelist.setEnabled(this.m.get(VAL_OREDICT) != 1 && (!keep || this.m.get(VAL_KEEPSTOCK) != 1));

		if (this.m.sideIndex() == -1)
			return;
		SideSelectView.drawFrame(g, 7, 27, 72, 51);
		SideSelectView.drawFrame(g, 75, 27, 168, 51);
	}

	@Override
	public void drawForeground(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		g.text(this.font(), this.mc.player.getInventory().getName(), 7, 77, GuiDraw.TEXT, false);
	}
}
