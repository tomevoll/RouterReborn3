package com.tomevoll.routerreborn.gui.block.modules.client;

import com.tomevoll.routerreborn.gui.block.modules.ModuleText;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public class TextView extends ModuleView {
	private final ModuleText m;

	public TextView(ModuleText module) {
		super(module);
		this.m = module;
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		int y = 28;
		for (final FormattedCharSequence line : this.font().split(Component.literal(this.m.getText()), 160)) {
			g.text(this.font(), line, 8, y, 0xFF000000, false);
			y += this.font().lineHeight;
		}
	}
}
