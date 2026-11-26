package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class ModuleRangeServer extends GuiModuleComon {

	private boolean		destroyFluid	= false;

	private int			maxRange		= -100;

	private int			rangeE			= -100;
	private int			rangeN			= -100;
	private int			rangeO			= -100;
	private int			rangeS			= -100;
	private int			rangeW			= -100;
	private boolean		showRange		= false;
	IGuiRangeSelectTile	tile;

	public ModuleRangeServer(IGuiRangeSelectTile tile, Direction side) {
		super(side);
		this.tile = tile;
	}

	@Override
	public void broadcastChanges(Inventory playerInv, AbstractGuiTile tile) {
		super.broadcastChanges(playerInv, tile);

		final int	N	= tile.getRange(Direction.NORTH);
		final int	S	= tile.getRange(Direction.SOUTH);
		final int	W	= tile.getRange(Direction.WEST);
		final int	E	= tile.getRange(Direction.EAST);
		final int	O	= tile.getOffsetY();

		if (tile.getMaxRange() != this.maxRange)
			this.sendToClient(0, tile.getMaxRange());

		if (N != this.rangeN)
			this.sendToClient(1, N);

		if (S != this.rangeS)
			this.sendToClient(2, S);

		if (W != this.rangeW)
			this.sendToClient(3, W);

		if (E != this.rangeE)
			this.sendToClient(4, E);

		if (O != this.rangeO)
			this.sendToClient(5, O);

		if (this.showRange != tile.getShowRange())
			this.sendToClient(6, tile.getShowRange() == true ? 1 : 0);

		if (this.destroyFluid != tile.getDestroyFluid())
			this.sendToClient(7, tile.getDestroyFluid() == true ? 1 : 0);

		this.rangeN = N;
		this.rangeS = S;
		this.rangeW = W;
		this.rangeE = E;
		this.rangeO = O;
		this.maxRange = tile.getMaxRange();
		this.showRange = tile.getShowRange();
		this.destroyFluid = tile.getDestroyFluid();

	}

	@Override
	public String getModuleID() {
		return "rangeselect";
	}

	@Override
	public void onNetworkMessage(int cmd, int val2, String val1) {
		super.onNetworkMessage(cmd, val2, val1);

		switch (cmd) {
		case 1:
			this.tile.setRange(Direction.NORTH, val2);
			break;
		case 2:
			this.tile.setRange(Direction.SOUTH, val2);
			break;
		case 3:
			this.tile.setRange(Direction.WEST, val2);
			break;
		case 4:
			this.tile.setRange(Direction.EAST, val2);
			break;
		case 5:
			this.tile.setOffsetY(val2);
			break;
		case 6:
			this.tile.setShowRange(val2 == 1);
			break;
		case 7:
			this.tile.setDestroyFluid(val2 == 1);
			break;
		case 8:
			this.tile.resetYLevel();
			break;
		default:
			break;
		}

	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
	}

}
