package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.gui.widget.GuiList;
import com.tomevoll.routerreborn.gui.widget.GuiList.ListItem;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.TranslatableComponent;

public class ModuleMachineFilterClient extends GuiModuleClient {
	boolean				blacklist	= false;
	private FlatButton	btndown;
	private FlatButton	btnup;
	private FlatButton	btnvisit;
	private FlatButton	btnwhitelist;
	ItemStack			icon;
	GuiList				lst;
	boolean				visitnear	= false;

	public ModuleMachineFilterClient(ItemStack icon, Direction side) {
		super(side);
		this.icon = icon;
	}

	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase guiScreenBase, GuiContainerBase container) {
		super.drawBackground(matrix, guiScreenBase, container);
		this.btnwhitelist.setImageIndex(this.blacklist ? 8 : 7, 0);
		this.btnwhitelist.setMessageString(this.blacklist ? "Blacklist" : "Whitelist");

		this.btnvisit.setImageIndex(this.visitnear ? 9 : 0, this.visitnear ? 0 : 1);
		this.btnvisit.setMessageString(this.visitnear ? "Visit Near" : "Visit All");

		this.btnup.setEnabled(this.lst.canScollUp);
		this.btndown.setEnabled(this.lst.canScrollDown);
	}

	@Override
	public ItemStack GetItem() {
		return this.icon;
	}

	@Override
	public String getModuleID() {
		return "machinefilter";
	}

	@Override
	public void initScreen(GuiScreenBase screen) {
		super.initScreen(screen);
		final int	k	= (screen.width - screen.getXSize()) / 2;
		final int	l	= (screen.height - screen.getYSize()) / 2;

		this.lst = new GuiList(k + 10, l + 27, 120, 50, (GuiList.IMultiListSelected) lst -> {
			String filt = "";
			for (final ListItem itm : lst)
				filt += itm.realname + ":";

			this.sendToServer(1, 0, filt);
		});

		this.btnup = new FlatButton(k + 131, l + 27, 10, 10, 4, 0, "Up", button -> {
			this.lst.scrollUp();
		});
		this.btndown = new FlatButton(k + 131, l + 67, 10, 10, 5, 0, "Down", button -> {
			this.lst.scrollDown();
		});
		this.btnwhitelist = new FlatButton(k + 153, l + 61, 17, 17, 7, 0, "WhiteList", button -> {
			this.blacklist = !this.blacklist;
			this.sendToServer(2, this.blacklist ? 1 : 0);
		});
		this.btnvisit = new FlatButton(k + 153, l + 41, 17, 17, 9, 0, "Visit Near", button -> {
			this.visitnear = !this.visitnear;
			this.sendToServer(3, this.visitnear ? 1 : 0);
		});

		this.addButton(this.lst);
		this.addButton(this.btnup);
		this.addButton(this.btndown);
		this.addButton(this.btnwhitelist);
		this.addButton(this.btnvisit);

	}

	@Override
	public void onNetworkMessage(int cmd, int val2, String val1) {
		if (cmd == 1) {
			this.lst.lst.clear();
			final String[] l = val1.split(":");

			for (final String rName : l) {
				final String	name	= rName.replace('|', ':');

				// if (!name.endsWith(".name"))
				// name += ".name";

				String			lName	= new TranslatableComponent(name).getString();	// LanguageMap.getInstance().getOrDefault(name).replace(".name", "");
				if (lName.equalsIgnoreCase("") || lName == null)
					lName = "NaN name";

				if (!rName.equalsIgnoreCase(""))
					this.lst.lst.add(this.lst.new ListItem(lName, rName));
			}
		}

		if (cmd == 2) {
			final String[] l = val1.split(":");
			this.lst.unselectAll();
			for (final String rName : l)
				if (rName.length() > 0)
					this.lst.selectFromText(rName);

		}
		if (cmd == 3)
			this.visitnear = val2 == 1;
		if (cmd == 4)
			this.blacklist = val2 == 1;
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
		this.setAllowShiftClick(false);
	}

}
