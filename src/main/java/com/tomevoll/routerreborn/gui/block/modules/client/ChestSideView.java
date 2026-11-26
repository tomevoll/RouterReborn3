package com.tomevoll.routerreborn.gui.block.modules.client;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Chest side tab: which face is being configured, plus a short hint above the 9 upgrade slots. */
public class ChestSideView extends ModuleView {

	public ChestSideView(GuiModule module) {
		super(module);
	}

	private static int sideColor(Direction d) {
		return switch (d) {
		case NORTH -> 0xFF33AA33;
		case SOUTH -> 0xFF3333AA;
		case WEST -> 0xFFAA3333;
		case EAST -> 0xFFAAAA33;
		case UP -> 0xFF55CCDD;
		case DOWN -> 0xFF996633;
		};
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		final Direction side = this.module.getSide();
		if (side == null)
			return;
		g.fill(8, 26, 16, 34, sideColor(side));
		GuiDraw.thinOutline(g, 8, 26, 8, 8, 0xFF202020);
		g.text(this.font(), Component.translatable("gui.routerreborn.chestside.title", Component.translatable("gui.routerreborn.side." + side.getSerializedName())), 20, 26,
				GuiDraw.TEXT, false);
		int y = 37; // two half-size lines between the title and the slots (slots start at y = 48)
		for (final FormattedCharSequence line : this.font().split(Component.translatable("gui.routerreborn.chestside.hint"), 320)) {
			g.pose().pushMatrix();
			g.pose().translate(8, y);
			g.pose().scale(0.5f, 0.5f);
			g.text(this.font(), line, 0, 0, GuiDraw.TEXT, false);
			g.pose().popMatrix();
			y += 5;
			if (y > 42)
				break;
		}
	}
}
