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

public class ModuleChestMainClient extends GuiModuleClient {

	public ModuleChestMainClient(Direction side) {
		super(side);

	}

	@Override
	public void drawBackground(MatrixStack matrix, GuiScreenBase guiScreenBase, GuiContainerBase container) {
		// guiScreenBase.drawEnergyBar(10, 28, 10, 50, container.getCapacityRF(), container.getStoredRF());
		// guiScreenBase.drawBurnBar(75, 47,container.getProgress(), container.getProgress(), false);
	}

	@Override
	public ItemStack GetItem() {
		return new ItemStack(ModBlocks.SPECIALCHEST_BLOCK);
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
		this.setShowPlayerSlots(true);
	}
}
