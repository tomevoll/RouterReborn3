package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.slots.GuiFakeSlotFakeInventory;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.Direction;

public class ModuleItemFilterServer extends GuiModuleComon {
	boolean	hasKeepInStock	= true;
	int		side			= -1;

	public ModuleItemFilterServer(Direction side) {
		super(side);
		this.direction = side.getIndex();
	}

	public ModuleItemFilterServer(Direction side, boolean showKeepStock) {
		super(side);
		this.direction = side.getIndex();
		this.hasKeepInStock = showKeepStock;
	}

	@Override
	public String getModuleID() {
		return "itemfilter";
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
		super.onNetworkMessage(id, value, text);
		if (id == 10) {
			this.sendToClient(0, this.container.getTileFakeInventory().getGuiValueOf(0, this.direction));
			this.sendToClient(1, this.container.getTileFakeInventory().getGuiValueOf(1, this.direction));
			this.sendToClient(2, this.container.getTileFakeInventory().getGuiValueOf(2, this.direction));
			this.sendToClient(3, this.container.getTileFakeInventory().getGuiValueOf(3, this.direction));
			this.sendToClient(4, this.container.getTileFakeInventory().getGuiValueOf(4, this.direction));
			this.sendToClient(5, this.container.getTileFakeInventory().getGuiValueOf(5, this.direction));
		} else {
			this.container.getTileFakeInventory().setValue(id, value, this.direction);
			this.sendToClient(id, this.container.getTileFakeInventory().getGuiValueOf(id, this.direction));
		}
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
		for (int i = 0; i < 9; i++)
			container.registerSlot(new GuiFakeSlotFakeInventory(tile, (this.hasKeepInStock ? i : i + 1), 8 + (i * 18), 54, this.direction));

	}

}
