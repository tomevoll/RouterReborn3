package com.tomevoll.routerreborn.gui.craftgrid.beta;

import com.tomevoll.routerreborn.gui.craftgrid.beta.inventory.InventoryGridItem;

import net.minecraft.world.item.ItemStack;

/** A visible cell of the scrolling storage view (not a real menu slot; clicks go through the grid packets). */
public class GridSlot {

	public int					x		= 0;
	public int					y		= 0;
	private int					index	= -1;
	private InventoryGridItem	inventory;

	public GridSlot(int x, int y, InventoryGridItem inv, int index) {
		this.x = x;
		this.y = y;
		this.inventory = inv;
		this.index = index;
	}

	public ItemStack getStack() {
		if (index < 0 || index >= inventory.getContainerSize())
			return ItemStack.EMPTY;

		return inventory.getItem(index);
	}

	public boolean isValid() {
		return inventory.getGridItem(index) != null;
	}

	public GridItem getGridItem() {
		if (index < 0)
			return null;

		return inventory.getGridItem(index);
	}
}
