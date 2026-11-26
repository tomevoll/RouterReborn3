package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class ModuleTextServer extends GuiModuleComon {

	String ID = "";

	public ModuleTextServer(String id, Direction side) {
		super(side);
		this.ID = id;
	}

	@Override
	public String getModuleID() {
		return this.ID;
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
		super.onNetworkMessage(id, value, text);
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
	}

}
