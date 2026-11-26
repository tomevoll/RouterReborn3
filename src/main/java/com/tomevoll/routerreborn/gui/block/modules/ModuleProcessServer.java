package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class ModuleProcessServer extends GuiModuleComon {

	public ModuleProcessServer(Direction side) {
		super(side);

	}

	@Override
	public String getModuleID() {
		return "process";
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
		this.addSlot(container, inv, tile, 50, 46, 0, false);
		this.addSlot(container, inv, tile, 105, 46, 1, true);

	}
}
