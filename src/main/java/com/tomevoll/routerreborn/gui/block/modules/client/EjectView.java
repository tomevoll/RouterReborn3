package com.tomevoll.routerreborn.gui.block.modules.client;

import com.tomevoll.routerreborn.gui.block.modules.ModuleEject;
import com.tomevoll.routerreborn.gui.widget.FlatButton;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;

public class EjectView extends SideSelectView {
	private final ModuleEject	m;
	private FlatButton			disBtn;

	public EjectView(ModuleEject module) {
		super(module);
		this.m = module;
	}

	@Override
	protected void init() {
		this.addSideButtons(d -> this.m.ejectSide.set(d.get3DDataValue()));
		this.disBtn = this.add(new FlatButton(0, 0, 15, 15, 6, 0, "Disable Eject", b -> this.m.ejectSide.set(-1)), 80, 45);
		this.disBtn.setColor(0.6f, 0.2f, 0.2f, 1f);
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.drawBackground(g, mouseX, mouseY, partialTick);
		final Direction d = this.m.getEjectSide();
		this.updateSideButtons(d, true);
		this.disBtn.selected = d == null;
	}
}
