package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class ModuleRedstoneServer extends GuiModuleComon {
	int					redStoneMode	= -1;
	IGuiRedstoneTile	tile;

	public ModuleRedstoneServer(IGuiRedstoneTile tile, Direction side) {
		super(side);
		this.tile = tile;
	}

	@Override
	public void broadcastChanges(Inventory playerInv, AbstractGuiTile tile) {
		super.broadcastChanges(playerInv, tile);

		if (tile instanceof IGuiRedstoneTile) {
			final IGuiRedstoneTile	r	= (IGuiRedstoneTile) tile;
			final int				val	= r.getRedstoneMode(this.direction);
			if (val != this.redStoneMode)
				this.sendToClient(1, val);

			this.redStoneMode = val;
		}
	}

	@Override
	public String getModuleID() {
		return "redstone";
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
		super.onNetworkMessage(id, value, text);
		if (id == 1)
			if (this.tile instanceof IGuiRedstoneTile) {
				final IGuiRedstoneTile r = this.tile;
				r.setRedstoneMode(value, this.direction);
			}
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
	}
}
