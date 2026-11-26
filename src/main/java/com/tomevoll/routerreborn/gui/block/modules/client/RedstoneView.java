package com.tomevoll.routerreborn.gui.block.modules.client;

import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstone;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.gui.widget.GuiList;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class RedstoneView extends ModuleView {
	private final ModuleRedstone	m;
	private GuiList					lst;
	private FlatButton				btnUp;
	private FlatButton				btnDown;

	public RedstoneView(ModuleRedstone module) {
		super(module);
		this.m = module;
	}

	@Override
	protected void init() {
		this.lst = this.add(new GuiList(0, 0, 120, 50, (GuiList.IListSelected) sel -> this.m.mode.set(Integer.parseInt(sel.realname))), 10, 27);
		for (final ModuleRedstone.RedstoneMode mode : this.m.getModes())
			this.lst.add(mode.displayName(), "" + mode.id());
		this.btnUp = this.add(new FlatButton(0, 0, 10, 10, 4, 0, "", b -> this.lst.scrollUp()), 131, 27);
		this.btnDown = this.add(new FlatButton(0, 0, 10, 10, 5, 0, "", b -> this.lst.scrollDown()), 131, 67);
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		this.lst.selectFromText("" + this.m.mode.get());
		this.btnUp.setEnabled(this.lst.canScollUp);
		this.btnDown.setEnabled(this.lst.canScrollDown);
	}
}
