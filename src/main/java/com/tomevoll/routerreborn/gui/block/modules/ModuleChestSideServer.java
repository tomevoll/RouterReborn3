package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class ModuleChestSideServer extends GuiModuleComon {

	Direction side;

	public ModuleChestSideServer(Direction side) {
		super(side);
		this.direction = side;
	}

	@Override
	public String getModuleID() {
		return "chestside";
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
		final int	i		= 48;

		final int	index	= (3 * 9) + (9 * this.direction.getIndex());

		for (int k = 0; k < 9; ++k)
			this.addUpgradeSlot(container, inv, tile, 8 + k * 18, i, k + index);

	}
}
