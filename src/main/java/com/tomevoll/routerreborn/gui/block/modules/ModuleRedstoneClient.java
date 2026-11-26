package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.gui.widget.GuiList;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Direction;

public class ModuleRedstoneClient extends GuiModuleClient {
	private FlatButton	btndown;
	private FlatButton	btnup;

	private GuiList		lst;
	int					redstoneMode	= -1;
	IGuiRedstoneTile	tile;

	public ModuleRedstoneClient(IGuiRedstoneTile tile, Direction side) {
		super(side);
		this.tile = tile;
	}

	public void AddRedstoneMode(String displayName, int id) {
		this.lst.lst.add(this.lst.new ListItem(displayName, "" + id));
	}

	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase guiScreenBase, GuiContainerBase container) {
		super.drawBackground(matrix, guiScreenBase, container);
		this.lst.setselectedIndex(this.redstoneMode);
		this.btnup.setEnabled(this.lst.canScollUp);
		this.btndown.setEnabled(this.lst.canScrollDown);
	}

	@Override
	public ItemStack GetItem() {
		return new ItemStack(Items.REDSTONE);
	}

	@Override
	public String getModuleID() {
		return "redstone";
	}

	@Override
	public void initScreen(GuiScreenBase screen) {
		super.initScreen(screen);

		final int	x	= (screen.width - screen.getXSize()) / 2;
		final int	y	= (screen.height - screen.getYSize()) / 2;

		this.lst = new GuiList(x + 10, y + 27, 120, 50, (GuiList.IListSelected) selection -> {
			this.redstoneMode = Integer.parseInt(selection.realname);
			this.sendToServer(1, Integer.parseInt(selection.realname));
		});

		this.tile.RegisterRedstoneModes(this, this.direction);

		this.btnup = new FlatButton(x + 131, y + 27, 10, 10, 4, 0, "", button -> {
			this.lst.scrollUp();
		});
		this.btndown = new FlatButton(x + 131, y + 67, 10, 10, 5, 0, "", button -> {
			this.lst.scrollDown();
		});

		this.addButton(this.lst);
		this.addButton(this.btnup);
		this.addButton(this.btndown);
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
		if (id == 1) {
			this.redstoneMode = value;
			// if(val2 != lst.getselectedindex())
			this.lst.setselectedIndex(this.redstoneMode);

		}
	}

	@Override
	public void registerItem(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {

		this.setAllowShiftClick(false);

	}

}
