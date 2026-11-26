package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.util.ItemFilter;

import net.minecraft.core.Direction;

/**
 * A tile with one item filter per face, edited in {@link ModuleSideConfig} (9 ghost slots + whitelist / match data).
 * Kept apart from the tile's {@link com.tomevoll.routerreborn.gui.block.IFakeInventory}, which some tiles (the router)
 * use for their own item filter tab.
 */
public interface ISideFilterTile {
	ItemFilter getSideFilter(Direction face);

	/** Called after the GUI changed a face's filter (mark the tile dirty). */
	void onSideFilterChanged(Direction face);

	/** True if the face's filter lets {@code stack} through; an empty filter accepts everything. */
	static boolean accepts(ItemFilter filter, net.minecraft.world.item.ItemStack stack) {
		for (int i = 0; i < filter.getSlotCount(); i++)
			if (!filter.getSlot(i).isEmpty())
				return filter.checkFilter(stack);
		return true;
	}
}
