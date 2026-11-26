package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public class Module18SlotClient extends GuiModuleClient {

	ItemStack	icon;
	boolean		showPower	= false;
	Direction	sidelocal;
	boolean isSplit =false;
	
	public Module18SlotClient(ItemStack icon, boolean showPower, Direction side) {
		super(side);
		this.showPower = showPower;
		this.icon = icon;
	}
	public Module18SlotClient(ItemStack icon, boolean showPower, Direction side, boolean splitSlots) {
		super(side);
		this.showPower = showPower;
		this.icon = icon;
		this.isSplit = splitSlots;
	}
	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase guiScreenBase, GuiContainerBase container) {
		// guiScreenBase.drawEnergyBar(10, 28, 10, 50, container.getCapacityRF(), container.getStoredRF());
		// guiScreenBase.drawBurnBar(75, 47,container.getProgress(), container.getProgress(), false);
		if (this.showPower)
			guiScreenBase.drawEnergyBar(10, 28, 10, 50, container.getCapacityRF(), container.getStoredRF());
	}

	@Override
	public ItemStack GetItem() {
		return this.icon;
	}

	@Override
	public String getModuleID() {
		return "18slot";
	}

	@Override
	public void onNetworkMessage(int id, int value, String text) {
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
		final int i = 28;
		if(!isSplit)
		{
			for (int l = 0; l < 3; ++l)
				for (int k = 0; k < 6; ++k)
					this.addSlot(container, inv, tile, (8 + (18 * 3)) + k * 18, l * 18 + i, k + (l * 6), false);
		}
		else
		{
			for (int l = 0; l < 3; ++l)
				for (int k = 0; k < 3; ++k)
					this.addSlot(container, inv, tile, (8 + (18 * 2)) + (k+4) * 18, l * 18 + i, k + (l * 3), false);
			
			for (int l = 0; l < 3; ++l)
				for (int k = 0; k < 3; ++k)
					this.addSlot(container, inv, tile, (8 + (18 * 2)) + (k) * 18, l * 18 + i, k + ((l+3) * 3), false);
		}
		
		this.setShowPlayerSlots(true);
	}
}
