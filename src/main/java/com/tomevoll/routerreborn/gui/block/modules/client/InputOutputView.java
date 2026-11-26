package com.tomevoll.routerreborn.gui.block.modules.client;

import com.tomevoll.routerreborn.gui.block.modules.ModuleInputOutput;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class InputOutputView extends ModuleView {
	private final ModuleInputOutput	m;
	private GuiCheckbox				btnExtract;
	private GuiCheckbox				btnOutput;

	public InputOutputView(ModuleInputOutput module) {
		super(module);
		this.m = module;
	}

	@Override
	protected void init() {
		this.btnExtract = this.add(new GuiCheckbox(0, 0, 10, 10, "Extract", b -> this.toggle(), this.m.isExtract()), 11, 31);
		this.btnOutput = this.add(new GuiCheckbox(0, 0, 10, 10, "Output", b -> this.toggle(), !this.m.isExtract()), 11, 41);
	}

	private void toggle() {
		final boolean extract = !this.m.isExtract();
		this.m.connectorType.set(extract ? TileConduit.CONNECTOR_INPUT : TileConduit.CONNECTOR_OUTPUT);
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		this.btnExtract.setChecked(this.m.connectorType.get() == TileConduit.CONNECTOR_INPUT);
		this.btnOutput.setChecked(this.m.connectorType.get() == TileConduit.CONNECTOR_OUTPUT);
		SideSelectView.drawFrame(g, 7, 27, 72, 51);
	}
}
