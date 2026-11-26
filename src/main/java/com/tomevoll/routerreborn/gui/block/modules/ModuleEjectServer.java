package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class ModuleEjectServer extends GuiModuleComon {
	Direction	ejectSide;
	IEjectTile	tile;

	public ModuleEjectServer(IEjectTile tile, Direction side) {
		super(side);
		this.tile = tile;
	}

	@Override
	public void broadcastChanges(Inventory playerInv, AbstractGuiTile tile) {
		super.broadcastChanges(playerInv, tile);
		final Direction f = this.tile.getEjectVal();

		if (f != this.ejectSide) {
			if (f == null)
				this.sendToClient(1, -1);
			else
				this.sendToClient(1, f.get3DDataValue());
			this.ejectSide = f;
		}

	}

	@Override
	public String getModuleID() {
		return "eject";
	}

	@Override
	public void onNetworkMessage(int cmd, int val2, String text) {
		super.onNetworkMessage(cmd, val2, text);
		if (cmd == 1)
			if (val2 == -1)
				this.tile.setEjectValue(null);
			else
				this.tile.setEjectValue(Direction.values()[val2]);
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
	}
}
