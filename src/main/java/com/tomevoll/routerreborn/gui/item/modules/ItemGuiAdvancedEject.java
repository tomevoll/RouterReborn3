package com.tomevoll.routerreborn.gui.item.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.gui.item.container.ItemScreenBase;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.items.ItemChestUpgradeAdvancedEject;
import com.tomevoll.routerreborn.items.ItemChestUpgradeExtractAdvanced;
import com.tomevoll.routerreborn.network.NetworkHandler;
import com.tomevoll.routerreborn.network.S01_GuiMessage;

public class ItemGuiAdvancedEject extends ItemGuiModuleBase {
	ItemScreenBase		base;
	public FlatButton	defaultBtn;
	public FlatButton	downBtn;
	public FlatButton	eastBtn;
	public FlatButton	northBtn;
	public FlatButton	southBtn;
	public FlatButton	upBtn;
	public FlatButton	westBtn;

	@Override
	public void registerButtons(ItemScreenBase base, int left, int top) {
		this.base = base;
		left += 99;
		// top += 1 ;
		final int offsety = 3;

		this.downBtn = new FlatButton(left + 34, top + 34 + offsety, 16, 16, 2, 0, "", button -> {
			this.upBtn.selected = false;
			this.downBtn.selected = true;
			this.northBtn.selected = false;
			this.southBtn.selected = false;
			this.westBtn.selected = false;
			this.eastBtn.selected = false;
			this.defaultBtn.selected = false;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(1, 0, "eject"));

		});
		this.upBtn = new FlatButton(left + 34, top + offsety, 16, 16, 2, 0, "", button -> {
			this.upBtn.selected = true;
			this.downBtn.selected = false;
			this.northBtn.selected = false;
			this.southBtn.selected = false;
			this.westBtn.selected = false;
			this.eastBtn.selected = false;
			this.defaultBtn.selected = false;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(1, 1, "eject"));
		});
		this.northBtn = new FlatButton(left + 34 + 17, top + 34 + offsety, 16, 16, 2, 0, "", button -> {
			this.upBtn.selected = false;
			this.downBtn.selected = false;
			this.northBtn.selected = true;
			this.southBtn.selected = false;
			this.westBtn.selected = false;
			this.eastBtn.selected = false;
			this.defaultBtn.selected = false;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(1, 2, "eject"));
		});
		this.southBtn = new FlatButton(left + 34, top + 17 + offsety, 16, 16, 2, 0, "", button -> {
			this.upBtn.selected = false;
			this.downBtn.selected = false;
			this.northBtn.selected = false;
			this.southBtn.selected = true;
			this.westBtn.selected = false;
			this.eastBtn.selected = false;
			this.defaultBtn.selected = false;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(1, 3, "eject"));
		});
		this.westBtn = new FlatButton(left + 17, top + 17 + offsety, 16, 16, 2, 0, "", button -> {
			this.upBtn.selected = false;
			this.downBtn.selected = false;
			this.northBtn.selected = false;
			this.southBtn.selected = false;
			this.westBtn.selected = true;
			this.eastBtn.selected = false;
			this.defaultBtn.selected = false;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(1, 4, "eject"));
		});
		this.eastBtn = new FlatButton(left + 34 + 17, top + 17 + offsety, 16, 16, 2, 0, "", button -> {
			this.upBtn.selected = false;
			this.downBtn.selected = false;
			this.northBtn.selected = false;
			this.southBtn.selected = false;
			this.westBtn.selected = false;
			this.eastBtn.selected = true;
			this.defaultBtn.selected = false;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(1, 5, "eject"));
		});
		this.defaultBtn = new FlatButton(left, top + 17 + offsety, 16, 16, 2, 0, "", button -> {
			this.upBtn.selected = false;
			this.downBtn.selected = false;
			this.northBtn.selected = false;
			this.southBtn.selected = false;
			this.westBtn.selected = false;
			this.eastBtn.selected = false;
			this.defaultBtn.selected = true;
			NetworkHandler.INSTANCE.sendToServer(new S01_GuiMessage(1, 6, "eject"));
		});

		base.RegisterButton(this.upBtn);
		base.RegisterButton(this.downBtn);
		base.RegisterButton(this.southBtn);
		base.RegisterButton(this.northBtn);
		base.RegisterButton(this.westBtn);
		base.RegisterButton(this.eastBtn);
		base.RegisterButton(this.defaultBtn);

		this.northBtn.ir = 0.2f;
		this.northBtn.ib = 0.6f;
		this.northBtn.ig = 0.2f;

		this.southBtn.ir = 0.2f;
		this.southBtn.ig = 0.6f;
		this.southBtn.ib = 0.2f;

		this.westBtn.ir = 0.6f;
		this.westBtn.ig = 0.2f;
		this.westBtn.ib = 0.2f;

		this.eastBtn.ir = 0.6f;
		this.eastBtn.ig = 0.6f;
		this.eastBtn.ib = 0.2f;

	}

	@Override
	public void renderBackground(MatrixStack matrixStack, float partialTicks, int mouseX, int mouseY) {

		this.northBtn.br = 0.3f;
		this.northBtn.bg = 0.7f;
		this.northBtn.bb = 0.3f;
		this.northBtn.ba = 1f;

		this.southBtn.br = 0.3f;
		this.southBtn.bg = 0.7f;
		this.southBtn.bb = 0.3f;
		this.southBtn.ba = 1f;

		this.eastBtn.br = 0.3f;
		this.eastBtn.bg = 0.7f;
		this.eastBtn.bb = 0.3f;
		this.eastBtn.ba = 1f;

		this.westBtn.br = 0.3f;
		this.westBtn.bg = 0.7f;
		this.westBtn.bb = 0.3f;
		this.westBtn.ba = 1f;

		this.upBtn.br = 0.3f;
		this.upBtn.bg = 0.7f;
		this.upBtn.bb = 0.3f;
		this.upBtn.ba = 1f;

		this.downBtn.br = 0.3f;
		this.downBtn.bg = 0.7f;
		this.downBtn.bb = 0.3f;
		this.downBtn.ba = 1f;

		this.defaultBtn.br = 0.3f;
		this.defaultBtn.bg = 0.7f;
		this.defaultBtn.bb = 0.3f;
		this.defaultBtn.ba = 1f;

		this.northBtn.setMessageString("North");
		this.southBtn.setMessageString("South");
		this.westBtn.setMessageString("West");
		this.eastBtn.setMessageString("East");
		this.upBtn.setMessageString("Top");
		this.downBtn.setMessageString("Bottom");
		this.defaultBtn.setMessageString("Default side");

		this.defaultBtn.selected = false;
		this.northBtn.selected = false;
		this.southBtn.selected = false;
		this.westBtn.selected = false;
		this.eastBtn.selected = false;
		this.upBtn.selected = false;
		this.downBtn.selected = false;

		switch (this.base.getContainer().myItem instanceof ItemChestUpgradeAdvancedEject ? ((ItemChestUpgradeAdvancedEject) this.base.getContainer().myItem).direction : ((ItemChestUpgradeExtractAdvanced) this.base.getContainer().myItem).direction) {
		case 1:
			this.upBtn.selected = true;
			break;
		case 0:
			this.downBtn.selected = true;
			break;
		case 2:
			this.northBtn.selected = true;
			break;
		case 3:
			this.southBtn.selected = true;
			break;
		case 4:
			this.westBtn.selected = true;
			break;
		case 5:
			this.eastBtn.selected = true;
			break;
		case 6:
			this.defaultBtn.selected = true;
			break;
		default:
			break;
		}

		this.base.drawFilledRect(matrixStack, 97, 2, 71, 53, 0xff7d8c9d, 0xff7d8c9d);
		this.base.drawFilledRect(matrixStack, 98, 3, 69, 51, 0xffa6a6a6, 0xffa6a6a6);

	}

}
