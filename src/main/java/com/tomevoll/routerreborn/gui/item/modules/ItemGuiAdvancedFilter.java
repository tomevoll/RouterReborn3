package com.tomevoll.routerreborn.gui.item.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.gui.item.container.ItemScreenBase;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;
import com.tomevoll.routerreborn.network.NetworkHandler;
import com.tomevoll.routerreborn.network.S01_GuiMessage;

public class ItemGuiAdvancedFilter extends ItemGuiModuleBase {
	ItemScreenBase base;

	@Override
	public void registerButtons(ItemScreenBase base, int left, int top) {
		this.base = base;
		final int topp = top + 3;

		base.RegisterButton(new GuiCheckbox(left + 126, topp + 33, 10, 10, "BlackList", (button) -> {
			boolean isBlack = base.getContainer().myItem.isBlackList(base.getContainer().myItemStack);
			base.getContainer().myItem.setBlackList(!isBlack, base.getContainer().myItemStack);
			isBlack = !isBlack;
			((GuiCheckbox) button).selected = isBlack;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(base.BLACKLIST_VALUE, isBlack ? 1 : 0, "filter"));
		}, base.getContainer().myItem.isBlackList(base.getContainer().myItemStack)));

		base.RegisterButton(new GuiCheckbox(left + 82, topp + 33, 10, 10, "Use Meta", (button) -> {
			boolean useMeta = base.getContainer().myItem.getUseMeta(base.getContainer().myItemStack);
			base.getContainer().myItem.setUseMeta(!useMeta, base.getContainer().myItemStack);
			useMeta = !useMeta;
			((GuiCheckbox) button).selected = useMeta;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(base.DAMAGE_VALUE, useMeta ? 0 : 1, "filter"));
		}, base.getContainer().myItem.getUseMeta(base.getContainer().myItemStack)));

		base.RegisterButton(new GuiCheckbox(left + 82, topp + 43, 10, 10, "Use NBT", (button) -> {
			boolean useNBT = base.getContainer().myItem.getUseNBT(base.getContainer().myItemStack);
			base.getContainer().myItem.setUseNBT(!useNBT, base.getContainer().myItemStack);
			useNBT = !useNBT;
			((GuiCheckbox) button).selected = useNBT;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(base.NBT_VALUE, useNBT ? 0 : 1, "filter"));

		}, base.getContainer().myItem.getUseNBT(base.getContainer().myItemStack)));

		/*
		 * base.RegisterButton(new FlatButton(left + 8 + (8 * 18), top + 40, 14, 14, (base.getContainer().myItem.isBlackList(base.getContainer().myItemStack) ? 8 : 7), 0,
		 * (base.getContainer().myItem.isBlackList(base.getContainer().myItemStack) ? "BlackList" : "WhiteList"), button -> { boolean isBlack = base.getContainer().myItem.isBlackList(base.getContainer().myItemStack);
		 *
		 * base.getContainer().myItem.setBlackList(!isBlack, base.getContainer().myItemStack); isBlack = !isBlack; NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(base.BLACKLIST_VALUE, isBlack ? 1 : 0, "filter")); ((FlatButton)
		 * button).setMessageString((base.getContainer().myItem.isBlackList(base.getContainer().myItemStack) ? "BlackList" : "WhiteList")); ((FlatButton)
		 * button).setImageIndex((base.getContainer().myItem.isBlackList(base.getContainer().myItemStack) ? 8 : 7), 0); }));
		 */
	}

	@Override
	public void renderBackground(MatrixStack matrixStack, float partialTicks, int mouseX, int mouseY) {
		this.base.drawFilledRect(matrixStack, 79, 33, 89, 22, 0xff7d8c9d, 0xff7d8c9d);
		this.base.drawFilledRect(matrixStack, 80, 34, 87, 20, 0xffa6a6a6, 0xffa6a6a6);
	}

}
