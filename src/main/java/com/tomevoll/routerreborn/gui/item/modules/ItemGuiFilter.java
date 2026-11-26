package com.tomevoll.routerreborn.gui.item.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.gui.item.container.ItemScreenBase;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;
import com.tomevoll.routerreborn.network.NetworkHandler;
import com.tomevoll.routerreborn.network.S01_GuiMessage;

public class ItemGuiFilter extends ItemGuiModuleBase {
	ItemScreenBase base;

	@Override
	public void registerButtons(ItemScreenBase base, int left, int top) {
		this.base = base;
		final int topp = top + 3;
		base.RegisterButton(new GuiCheckbox(left + 125, topp + 43, 10, 10, "BlackList", (button) -> {
			boolean isBlack = base.getContainer().myItem.isBlackList(base.getContainer().myItemStack);
			base.getContainer().myItem.setBlackList(!isBlack, base.getContainer().myItemStack);
			isBlack = !isBlack;
			((GuiCheckbox) button).selected = isBlack;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(base.BLACKLIST_VALUE, isBlack ? 1 : 0, "filter"));
		}, base.getContainer().myItem.isBlackList(base.getContainer().myItemStack)));
	}

	@Override
	public void renderBackground(MatrixStack matrixStack, float partialTicks, int mouseX, int mouseY) {
		this.base.drawFilledRect(matrixStack, 122, 43, 46, 12, 0xff7d8c9d, 0xff7d8c9d);
		this.base.drawFilledRect(matrixStack, 123, 44, 44, 10, 0xffa6a6a6, 0xffa6a6a6);

	}
}
