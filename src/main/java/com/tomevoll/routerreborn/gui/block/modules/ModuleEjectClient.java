package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public class ModuleEjectClient extends GuiModuleClient {

	public FlatButton	disBtn;
	public FlatButton	downBtn;
	public FlatButton	eastBtn;
	Direction			ejectSide;
	ItemStack			icon	= ItemStack.EMPTY;
	public FlatButton	northBtn;
	public FlatButton	southBtn;
	IEjectTile			tile;
	public FlatButton	upBtn;
	public FlatButton	westBtn;

	public ModuleEjectClient(ItemStack icon, IEjectTile tile, Direction side) {
		super(side);
		this.icon = icon;
		this.tile = tile;
	}

	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase guiScreenBase, GuiContainerBase container) {
		super.drawBackground(matrix, guiScreenBase, container);
		final int	x	= (this.screen.width - this.screen.getXSize()) / 2;
		final int	y	= (this.screen.height - this.screen.getYSize()) / 2;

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

		this.disBtn.br = 0.3f;
		this.disBtn.bg = 0.7f;
		this.disBtn.bb = 0.3f;
		this.disBtn.ba = 1f;

		this.northBtn.setMessageString("North");
		this.southBtn.setMessageString("South");
		this.westBtn.setMessageString("West");
		this.eastBtn.setMessageString("East");
		this.upBtn.setMessageString("Top");
		this.downBtn.setMessageString("Bottom");
		this.disBtn.setMessageString("Disable Eject");

		this.northBtn.selected = false;
		this.southBtn.selected = false;
		this.westBtn.selected = false;
		this.eastBtn.selected = false;
		this.upBtn.selected = false;
		this.downBtn.selected = false;
		this.disBtn.selected = false;

		this.northBtn.setEnabled(true);
		this.southBtn.setEnabled(true);
		this.westBtn.setEnabled(true);
		this.eastBtn.setEnabled(true);
		this.upBtn.setEnabled(true);
		this.downBtn.setEnabled(true);
		this.disBtn.setEnabled(true);

		if (this.ejectSide != null)
			switch (this.ejectSide) {
			case UP:
				this.upBtn.selected = true;
				break;
			case DOWN:
				this.downBtn.selected = true;
				break;
			case NORTH:
				this.northBtn.selected = true;
				break;
			case SOUTH:
				this.southBtn.selected = true;
				break;
			case WEST:
				this.westBtn.selected = true;
				break;
			case EAST:
				this.eastBtn.selected = true;
				break;
			default:
				this.disBtn.selected = true;
				break;
			}
		else
			this.disBtn.selected = true;

		// gui.drawRect(x1, y1, x2, y2, 0xff7d8c9d);
		// gui.drawRect(x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xffa6a6a6);

		final int	x1	= x + 75;
		final int	x2	= x1 + 89;
		final int	y1	= y + 27;
		final int	y2	= y1 + 51;

		GuiScreenBase.drawRect(x1, y1, x2, y2, 0xff7d8c9d);
		GuiScreenBase.drawRect(x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xffa6a6a6);

	}

	@Override
	public ItemStack GetItem() {
		return this.icon;
	}

	@Override
	public String getModuleID() {
		return "eject";
	}

	@Override
	public void initScreen(GuiScreenBase screen) {
		super.initScreen(screen);
		final int	x	= (screen.width - screen.getXSize()) / 2;
		final int	y	= (screen.height - screen.getYSize()) / 2;

		this.upBtn = new FlatButton(x + 130, 3 + y + 24 + 2, 15, 15, 2, 0, "", button -> {
			this.sendToServer(1, 1);
		});
		this.downBtn = new FlatButton(x + 130, y + 62 - 3 + 2, 15, 15, 2, 0, "", button -> {
			this.sendToServer(1, 0);
		});
		this.southBtn = new FlatButton(x + 130, y + 43 + 2, 15, 15, 2, 0, "", button -> {
			this.sendToServer(1, 3);
		});
		this.northBtn = new FlatButton(x + 149 - 3, y + 62 - 3 + 2, 15, 15, 2, 0, "", button -> {
			this.sendToServer(1, 2);
		});
		this.westBtn = new FlatButton(3 + x + 111, y + 43 + 2, 15, 15, 2, 0, "", button -> {
			this.sendToServer(1, 4);
		});
		this.eastBtn = new FlatButton(x + 149 - 3, y + 43 + 2, 15, 15, 2, 0, "", button -> {
			this.sendToServer(1, 5);
		});
		this.disBtn = new FlatButton(x + 80, y + 45, 15, 15, 6, 0, "", button -> {
			this.sendToServer(1, -1);
		});

		this.addButton(this.downBtn);
		this.addButton(this.upBtn);
		this.addButton(this.northBtn);
		this.addButton(this.southBtn);
		this.addButton(this.westBtn);
		this.addButton(this.eastBtn);
		this.addButton(this.disBtn);

		this.southBtn.ir = 0.2f;
		this.southBtn.ib = 0.6f;
		this.southBtn.ig = 0.2f;

		this.northBtn.ir = 0.2f;
		this.northBtn.ig = 0.6f;
		this.northBtn.ib = 0.2f;

		this.westBtn.ir = 0.6f;
		this.westBtn.ig = 0.2f;
		this.westBtn.ib = 0.2f;

		this.eastBtn.ir = 0.6f;
		this.eastBtn.ig = 0.6f;
		this.eastBtn.ib = 0.2f;

		this.disBtn.ir = 0.6f;
		this.disBtn.ig = 0.2f;
		this.disBtn.ib = 0.2f;

	}

	@Override
	public void onNetworkMessage(int cmd, int val2, String text) {
		if (cmd == 1)
			if (val2 == -1)
				this.ejectSide = null;
			else
				this.ejectSide = Direction.values()[val2];

	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
	}

}
