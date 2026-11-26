package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.gui.widget.FlatButton;
import com.tomevoll.routerreborn.gui.widget.GuiCheckbox;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public class ModuleRangeClient extends GuiModuleClient {
	private FlatButton	btndownE;
	private FlatButton	btndownN;
	private FlatButton	btndownS;
	private FlatButton	btndownW;
	private FlatButton	btndownY;
	private FlatButton	btnReset;
	private FlatButton	btnupE;
	private FlatButton	btnupN;
	private FlatButton	btnupS;
	private FlatButton	btnupW;
	private FlatButton	btnupY;
	private GuiCheckbox	checkDestroyFluid;

	private GuiCheckbox	checkShowRange;
	private int			destroyFluid		= 0;

	ItemStack			icon;
	private int			maxRange			= 0;

	private int			rangeE				= 0;
	private int			rangeN				= 0;

	private int			rangeO				= 0;
	private int			rangeS				= 0;
	private int			rangeW				= 0;

	private boolean		showDestroyFluid	= true;
	private int			showRange			= 0;

	private boolean		showRestart			= true;
	IGuiRangeSelectTile	tile;

	public ModuleRangeClient(IGuiRangeSelectTile tile, ItemStack icon, Direction side) {
		super(side);
		this.icon = icon;
		this.tile = tile;
		// setShowPlayerSlots(false);
	}

	public ModuleRangeClient(IGuiRangeSelectTile tile, ItemStack icon, Direction side, boolean showDestroyFluid, boolean showRestart) {
		super(side);
		this.icon = icon;
		this.tile = tile;
		// setShowPlayerSlots(false);
		this.showDestroyFluid = showDestroyFluid;
		this.showRestart = showRestart;
	}

	private int checkRange(int newRange) {
		if (newRange < -2)
			return -2;

		if (newRange > this.maxRange)
			return this.maxRange;

		return newRange;

	}

	@SuppressWarnings("deprecation")
	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase gui, GuiContainerBase container) {
		super.drawBackground(matrix, gui, container);
		final int		Left	= (gui.width - gui.getXSize()) / 2;
		final int		Top		= (gui.height - gui.getYSize()) / 2;

		final Minecraft	mc		= Minecraft.getInstance();
		this.checkShowRange.setMessageString("Show range");
		this.checkShowRange.selected = this.showRange == 1;
		this.checkDestroyFluid.selected = this.destroyFluid == 1;

		this.tile.setShowRange(this.showRange == 1);
		mc.font.drawString(matrix, "Range Select", Left + 11, Top + 22, 4210752);

		mc.font.drawString(matrix, "N", Left + 13, Top + 33, 4210752);
		mc.font.drawString(matrix, "" + this.rangeN, Left + 17 - (mc.font.width("" + this.rangeN) / 2), Top + 53, 4210752);

		mc.font.drawString(matrix, "S", Left + 33, Top + 33, 4210752);
		mc.font.drawString(matrix, "" + this.rangeS, Left + 37 - (mc.font.width("" + this.rangeS) / 2), Top + 53, 4210752);

		mc.font.drawString(matrix, "W", Left + 53, Top + 33, 4210752);
		mc.font.drawString(matrix, "" + this.rangeW, Left + 57 - (mc.font.width("" + this.rangeW) / 2), Top + 53, 4210752);

		mc.font.drawString(matrix, "E", Left + 73, Top + 33, 4210752);
		mc.font.drawString(matrix, "" + this.rangeE, Left + 77 - (mc.font.width("" + this.rangeE) / 2), Top + 53, 4210752);

		mc.font.drawString(matrix, "Level offset", Left + 108, Top + 33, 4210752);
		mc.font.drawString(matrix, "" + this.rangeO, Left + 164 - (mc.font.width("" + this.rangeO) / 2), Top + 53, 4210752);
		RenderSystem._enableAlphaTest();

	}

	@Override
	public ItemStack GetItem() {
		return this.icon;
	}

	@Override
	public String getModuleID() {
		return "rangeselect";
	}

	@Override
	public void initScreen(GuiScreenBase screen) {
		super.initScreen(screen);
		final int	Left	= (screen.width - screen.getXSize()) / 2;
		final int	Top		= (screen.height - screen.getYSize()) / 2;

		this.btnupN = new FlatButton(Left + 11, 42 + Top, 10, 10, 4, 0, "", button -> {
			this.rangeN = this.checkRange(++this.rangeN);
			this.sendToServer(1, this.rangeN);
		});
		this.btndownN = new FlatButton(Left + 11, 62 + Top, 10, 10, 5, 0, "", button -> {
			this.rangeN = this.checkRange(--this.rangeN);
			this.sendToServer(1, this.rangeN);
		});

		this.btnupS = new FlatButton(Left + 31, 42 + Top, 10, 10, 4, 0, "", button -> {
			this.rangeS = this.checkRange(++this.rangeS);
			this.sendToServer(2, this.rangeS);
		});
		this.btndownS = new FlatButton(Left + 31, 62 + Top, 10, 10, 5, 0, "", button -> {
			this.rangeS = this.checkRange(--this.rangeS);
			this.sendToServer(2, this.rangeS);
		});

		this.btnupW = new FlatButton(Left + 51, 42 + Top, 10, 10, 4, 0, "", button -> {
			this.rangeW = this.checkRange(++this.rangeW);
			this.sendToServer(3, this.rangeW);

		});
		this.btndownW = new FlatButton(Left + 51, 62 + Top, 10, 10, 5, 0, "", button -> {
			this.rangeW = this.checkRange(--this.rangeW);
			this.sendToServer(3, this.rangeW);

		});

		this.btnupE = new FlatButton(Left + 71, 42 + Top, 10, 10, 4, 0, "", button -> {
			this.rangeE = this.checkRange(++this.rangeE);
			this.sendToServer(4, this.rangeE);

		});
		this.btndownE = new FlatButton(Left + 71, 62 + Top, 10, 10, 5, 0, "", button -> {
			this.rangeE = this.checkRange(--this.rangeE);
			this.sendToServer(4, this.rangeE);

		});

		this.btnupY = new FlatButton(Left + 158, 42 + Top, 10, 10, 4, 0, "", button -> {
			this.rangeO++;
			this.sendToServer(5, this.rangeO);

		});
		this.btndownY = new FlatButton(Left + 158, 62 + Top, 10, 10, 5, 0, "", button -> {
			this.rangeO--;
			this.sendToServer(5, this.rangeO);

		});

		this.resetButton = new FlatButton(Left + 101, 52 + Top, 28, 10, -1, 1, "Restart", button -> {

			this.sendToServer(8, 1);

		});

		this.checkShowRange = new GuiCheckbox(Left + 10, 76 + Top, 10, 10, "Show Range", button -> {
			if (this.showRange == 0)
				this.showRange = 1;
			else
				this.showRange = 0;
			this.checkShowRange.selected = this.showRange == 1;
			this.sendToServer(6, this.showRange);

		}, this.tile.getShowRange());

		this.checkDestroyFluid = new GuiCheckbox(Left + 113, 76 + Top, 10, 10, "Destroy fluid", button -> {
			if (this.destroyFluid == 0)
				this.destroyFluid = 1;
			else
				this.destroyFluid = 0;
			this.checkDestroyFluid.selected = this.destroyFluid == 1;
			this.sendToServer(7, this.destroyFluid);

		}, this.tile.getDestroyFluid());

		this.addButton(this.btnupN);
		this.addButton(this.btndownN);
		this.addButton(this.btnupE);
		this.addButton(this.btndownE);
		this.addButton(this.btnupS);
		this.addButton(this.btndownS);
		this.addButton(this.btnupW);
		this.addButton(this.btndownW);
		this.addButton(this.btnupY);
		this.addButton(this.btndownY);
		this.addButton(this.checkShowRange);
		if (this.showDestroyFluid)
			this.addButton(this.checkDestroyFluid);
		if (this.showRestart)
			this.addButton(this.resetButton);
	}

	@Override
	public void onNetworkMessage(int cmd, int val2, String val1) {
		super.onNetworkMessage(cmd, val2, val1);

		switch (cmd) {
		case 0:
			this.maxRange = val2;

			break;
		case 1:
			this.rangeN = val2;
			this.tile.setRange(Direction.NORTH, val2);
			break;
		case 2:
			this.rangeS = val2;
			this.tile.setRange(Direction.SOUTH, val2);
			break;
		case 3:
			this.rangeW = val2;
			this.tile.setRange(Direction.WEST, val2);
			break;
		case 4:
			this.rangeE = val2;
			this.tile.setRange(Direction.EAST, val2);
			break;
		case 5:
			this.rangeO = val2;
			this.tile.setOffsetY(val2);
			break;
		case 6:
			this.showRange = val2;
			break;
		case 7:
			this.destroyFluid = val2;
		default:
			break;
		}

	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
	}

}
