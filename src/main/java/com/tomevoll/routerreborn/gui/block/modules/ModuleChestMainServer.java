package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class ModuleChestMainServer extends GuiModuleComon {

	public ModuleChestMainServer(Direction side) {
		super(side);

	}

	@Override
	public String getModuleID() {
		return "chest";
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {

	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {

		final int i = 28;

		for (int l = 0; l < 3; ++l)
			for (int k = 0; k < 9; ++k)
				this.addSlot(container, inv, tile, 8 + k * 18, l * 18 + i, k + (l * 9), false);
	}
}
