package com.tomevoll.routerreborn.gui.item;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.gui.item.container.ItemScreenBase;

public abstract class ItemGuiModuleBase {

	public abstract void registerButtons(ItemScreenBase base, int left, int top);

	public abstract void renderBackground(MatrixStack matrixStack, float partialTicks, int mouseX, int mouseY);
}
