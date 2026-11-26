package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class Module10SlotServer extends GuiModuleComon {
	public Module10SlotServer(Direction side) {
		super(side);

	}

	@Override
	public String getModuleID() {
		return "10slot";
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {

		final int i = 28;

		for (int l = 0; l < 3; ++l)
			for (int k = 0; k < 3; ++k)
				this.addSlot(container, inv, tile, (8 + (18 * 3)) + k * 18, l * 18 + i, k + (l * 3), false);
		this.addSlot(container, inv, tile, 26, 28, 9, false);
	}

}
