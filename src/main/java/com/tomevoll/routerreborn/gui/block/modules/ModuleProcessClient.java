package com.tomevoll.routerreborn.gui.block.modules;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.GuiModuleClient;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.container.GuiScreenBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

public class ModuleProcessClient extends GuiModuleClient {

	public ModuleProcessClient(Direction side) {
		super(side);

	}

	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase guiScreenBase, GuiContainerBase container) {
		guiScreenBase.drawEnergyBar(10, 28, 10, 50, container.getCapacityRF(), container.getStoredRF());
		guiScreenBase.drawProgressBar(75, 47, container.getProgress(), container.getProgress(), false);
	}

	@Override
	public ItemStack GetItem() {
		return new ItemStack(ModBlocks.FURNACE_BLOCK);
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
		this.setShowPlayerSlots(true);
	}
}
