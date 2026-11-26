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

public class ModuleChestSideClient extends GuiModuleClient {

	public ModuleChestSideClient(Direction side) {
		super(side);
		this.direction = side;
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

		this.setShowPlayerSlots(true);
	}
}
