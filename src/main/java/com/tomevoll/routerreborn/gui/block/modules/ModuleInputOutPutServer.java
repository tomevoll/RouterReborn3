package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class ModuleInputOutPutServer extends GuiModuleComon {
	int side = -1;

	public ModuleInputOutPutServer(Direction side) {
		super(side);
		this.direction = side.getIndex();
	}

	@Override
	public String getModuleID() {
		return "inout";
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
		if (id == 10)
			this.sendToClient(0, this.container.getTileFakeInventory().getGuiValueOf(0, this.direction));
		else {
			this.container.getTileFakeInventory().setValue(id, value, this.direction);
			this.sendToClient(id, this.container.getTileFakeInventory().getGuiValueOf(id, this.direction));
		}
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
	}
}
