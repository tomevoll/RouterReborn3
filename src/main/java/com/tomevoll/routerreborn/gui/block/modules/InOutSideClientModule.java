package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.gui.block.slots.GuiFakeSlotFakeInventory;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.gui.widget.GuiUtil;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public class InOutSideClientModule extends GuiModuleClient {
	public FlatButton	downBtn;
	public FlatButton	eastBtn;
	ItemStack			icon;
	public FlatButton	inoutBtn;
	int					InOutMode	= 1;
	public FlatButton	northBtn;
	Direction			side;
	int					slot		= 0;
	public FlatButton	slotaddBtn;
	boolean				slotmode	= false;
	public FlatButton	slotmodeBtn;
	public FlatButton	slotremBtn;
	public FlatButton	southBtn;
	IInOutSideTile		tile;
	public FlatButton	upBtn;
	public FlatButton	westBtn;

	public InOutSideClientModule(ItemStack icon, IInOutSideTile tile, Direction side) {
		super(side);
		this.icon = icon;
		this.tile = tile;
	}

	private void buttonClick(Direction dir) {
		this.sendToServer(1, dir.getIndex());
	}

	private void buttonInOut() {
		if (this.InOutMode == 1)
			this.InOutMode = 0;
		else
			this.InOutMode = 1;
		this.sendToServer(2, this.InOutMode);
	}

	@SuppressWarnings("deprecation")
	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase guiScreenBase, GuiContainerBase container) {
		super.drawBackground(matrix, guiScreenBase, container);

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

		this.inoutBtn.br = 0.3f;
		this.inoutBtn.bg = 0.7f;
		this.inoutBtn.bb = 0.3f;
		this.inoutBtn.ba = 1f;

		this.northBtn.setMessageString("North");
		this.southBtn.setMessageString("South");
		this.westBtn.setMessageString("West");
		this.eastBtn.setMessageString("East");
		this.upBtn.setMessageString("Top");
		this.downBtn.setMessageString("Bottom");
		this.inoutBtn.setMessageString(this.InOutMode == 1 ? "Extract" : "Output");

		this.inoutBtn.setImageIndex(this.InOutMode, 0);

		this.slotmodeBtn.setMessageString("Slot/Side mode");
		this.slotaddBtn.setMessageString("+1, Hold shift for +10");
		this.slotremBtn.setMessageString("-1, Hold shift for -10");

		this.northBtn.selected = false;
		this.southBtn.selected = false;
		this.westBtn.selected = false;
		this.eastBtn.selected = false;
		this.upBtn.selected = false;
		this.downBtn.selected = false;
		this.inoutBtn.selected = false;

		if (!this.slotmode) {
			this.northBtn.setEnabled(true);
			this.southBtn.setEnabled(true);
			this.westBtn.setEnabled(true);
			this.eastBtn.setEnabled(true);
			this.upBtn.setEnabled(true);
			this.downBtn.setEnabled(true);

			this.slotaddBtn.setEnabled(false);
			this.slotremBtn.setEnabled(false);
		} else {
			this.northBtn.setEnabled(false);
			this.southBtn.setEnabled(false);
			this.westBtn.setEnabled(false);
			this.eastBtn.setEnabled(false);
			this.upBtn.setEnabled(false);
			this.downBtn.setEnabled(false);

			this.slotaddBtn.setEnabled(true);
			this.slotremBtn.setEnabled(this.slot > 0);

		}

		this.inoutBtn.setEnabled(true);

		if (this.direction != null && !this.slotmode)
			switch (this.direction) {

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
				// disBtn.selected = true;
				break;
			}

		final int	x		= (this.screen.width - this.screen.getXSize()) / 2;
		final int	y		= (this.screen.height - this.screen.getYSize()) / 2;
		final int	slotX	= 3 + x + 111 - 14 - 4 - 14;
		final int	slotY	= y + 43 + 5;

		int			x1		= x + 75;
		int			x2		= x1 + 89;
		final int	y1		= y + 27;
		int			y2		= y1 + 51;

		GuiUtil.drawRect(x1, y1, x2, y2, 0xff7d8c9d);
		GuiUtil.drawRect(x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xffa6a6a6);

		x1 = x + 8;
		x2 = x1 + 24;
		y2 = y1 + 39;
		GuiUtil.drawRect(x1, y1, x2, y2, 0xff7d8c9d);
		GuiUtil.drawRect(x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xffa6a6a6);

		this.mc.font.drawShadow(matrix, "" + this.slot, slotX, slotY, this.slotmode ? 0xffffffff : 0xffa6a6a6);
		RenderSystem._enableAlphaTest();
	}

	@Override
	public ItemStack GetItem() {
		return this.icon;
	}

	@Override
	public String getModuleID() {
		return "inoutside";
	}

	@Override
	public void initScreen(GuiScreenBase screen) {
		super.initScreen(screen);
		final int	x	= (screen.width - screen.getXSize()) / 2;
		final int	y	= (screen.height - screen.getYSize()) / 2;

		this.upBtn = new FlatButton(x + 130, 3 + y + 24 + 2, 15, 15, 2, 0, null, button -> this.buttonClick(Direction.UP));
		this.downBtn = new FlatButton(x + 130, y + 62 - 3 + 2, 15, 15, 2, 0, null, button -> this.buttonClick(Direction.DOWN));
		this.southBtn = new FlatButton(x + 130, y + 43 + 2, 15, 15, 2, 0, null, button -> this.buttonClick(Direction.SOUTH));
		this.northBtn = new FlatButton(x + 149 - 3, y + 62 - 3 + 2, 15, 15, 2, 0, null, button -> this.buttonClick(Direction.NORTH));
		this.westBtn = new FlatButton(3 + x + 111, y + 43 + 2, 15, 15, 2, 0, null, button -> this.buttonClick(Direction.WEST));
		this.eastBtn = new FlatButton(x + 149 - 3, y + 43 + 2, 15, 15, 2, 0, null, button -> this.buttonClick(Direction.EAST));

		this.inoutBtn = new FlatButton(x + 12, y + 29, 15, 15, 6, 0, null, button -> this.buttonInOut());

		this.slotmodeBtn = new FlatButton(3 + x + 111 - 14 - 4, y + 43 + 2, 15, 15, 3, 0, null, button -> this.slotModeClick());
		this.slotaddBtn = new FlatButton(3 + x + 111 - 14 - 4 - 14 - 4, y + 43 + 2 - 16, 15, 15, 4, 0, null, button -> this.slotIndexClick(1));
		this.slotremBtn = new FlatButton(3 + x + 111 - 14 - 4 - 14 - 4, y + 43 + 2 + 16, 15, 15, 5, 0, null, button -> this.slotIndexClick(-1));

		this.addButton(this.downBtn);
		this.addButton(this.upBtn);
		this.addButton(this.northBtn);
		this.addButton(this.southBtn);
		this.addButton(this.westBtn);
		this.addButton(this.eastBtn);
		this.addButton(this.inoutBtn);
		this.addButton(this.slotmodeBtn);
		this.addButton(this.slotaddBtn);
		this.addButton(this.slotremBtn);

		this.northBtn.ir = 0.2f;
		this.northBtn.ig = 0.6f;
		this.northBtn.ib = 0.2f;

		this.southBtn.ir = 0.2f;
		this.southBtn.ib = 0.6f;
		this.southBtn.ig = 0.2f;

		this.westBtn.ir = 0.6f;
		this.westBtn.ig = 0.2f;
		this.westBtn.ib = 0.2f;

		this.eastBtn.ir = 0.6f;
		this.eastBtn.ig = 0.6f;
		this.eastBtn.ib = 0.2f;

		this.inoutBtn.ir = 1f;
		this.inoutBtn.ig = 1f;
		this.inoutBtn.ib = 1f;

		int			x1	= x + 75;
		int			x2	= x1 + 89;
		final int	y1	= y + 27;
		int			y2	= y1 + 51;

		GuiScreenBase.drawRect(x1, y1, x2, y2, 0xff7d8c9d);
		GuiScreenBase.drawRect(x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xffa6a6a6);

		x1 = x + 8;
		x2 = x1 + 24;
		y2 = y1 + 39;
		GuiScreenBase.drawRect(x1, y1, x2, y2, 0xff7d8c9d);
		GuiScreenBase.drawRect(x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xffa6a6a6);

	}

	@Override
	public void onNetworkMessage(int cmd, int val2, String text) {
		switch (cmd) {
		case 1:
			this.direction = Direction.values()[val2];
			break;
		case 2:
			this.InOutMode = val2;
			break;
		case 3:
			this.slotmode = val2 == 1;
			break;
		case 4:
			this.slot = val2;
		default:
			break;
		}
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
		this.addCustomSlot(new GuiFakeSlotFakeInventory(tile, 0, 12, 29 + 18, -1));
	}

	private void slotIndexClick(int i) {
		this.slot += i;
		if (this.slot < 0)
			this.slot = 0;
		this.sendToServer(4, this.slot);
	}

	private void slotModeClick() {
		this.slotmode = !this.slotmode;
		this.sendToServer(3, this.slotmode ? 1 : 0);
	}

}
