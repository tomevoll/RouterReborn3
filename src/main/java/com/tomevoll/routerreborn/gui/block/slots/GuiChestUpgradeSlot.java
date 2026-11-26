package com.tomevoll.routerreborn.gui.block.slots;

import com.tomevoll.routerreborn.iface.IChestUpgrade;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class GuiChestUpgradeSlot extends GuiSlot {

	public GuiChestUpgradeSlot(Container inventoryIn, int index, int xPosition, int yPosition) {
		super(inventoryIn, index, xPosition, yPosition);

	}

	/**
	 * Check if the stack is allowed to be placed in this slot, used for armor slots as well as furnace fuel.
	 */
	@Override
	public boolean mayPlace(ItemStack stack) {
		return stack.getItem() instanceof IChestUpgrade;
	}

}
