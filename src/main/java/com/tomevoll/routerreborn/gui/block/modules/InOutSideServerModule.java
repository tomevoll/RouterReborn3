package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.slots.GuiFakeSlotFakeInventory;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class InOutSideServerModule extends GuiModuleComon {
	int				inoutmode	= -1;
	Direction		sidelocal;
	int				slot		= -1;
	boolean			slotMode	= false;
	IInOutSideTile	tile;

	public InOutSideServerModule(IInOutSideTile tile, Direction side) {
		super(side);
		this.tile = tile;

	}

	@Override
	public void broadcastChanges(Inventory playerInv, AbstractGuiTile tiles) {
		final IInOutSideTile	tile	= (IInOutSideTile) tiles;
		final Direction			s		= Direction.values()[tile.getInOutSide()];
		if (s != this.sidelocal) {
			this.sendToClient(1, s.getIndex());
			this.sidelocal = s;
		}
		final int i = tile.getInOutMode();
		if (this.inoutmode != i) {
			this.sendToClient(2, i);
			this.inoutmode = i;
		}

		final boolean isSlot = tile.getIsSlotMode();
		if (this.slotMode != isSlot) {
			this.slotMode = isSlot;
			this.sendToClient(3, this.slotMode ? 1 : 0);
		}

		final int sl = tile.getInOutSlot();
		if (sl != this.slot) {
			this.slot = sl;
			this.sendToClient(4, this.slot);
		}
	}

	@Override
	public String getModuleID() {
		return "inoutside";
	}

	@Override
	public void onNetworkMessage(int cmd, int val2, String text) {
		super.onNetworkMessage(cmd, val2, text);
		switch (cmd) {
		case 1:
			this.tile.setInOutSide(val2);
			break;
		case 2:
			this.tile.setInOutMode(val2);
			break;
		case 3:
			this.tile.setIsSlotMode(val2 == 1);
			break;
		case 4:
			this.tile.setInOutSlot(val2);
			break;
		default:
			break;
		}
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {

		this.addCustomSlot(new GuiFakeSlotFakeInventory(tile, 0, 0, 0, -1));

	}
}
