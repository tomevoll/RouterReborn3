package com.tomevoll.routerreborn.iface;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;

public interface IChestUpgrade {
	/**
	 * @param world
	 * @param side     - Your side for the upgrade, used to grab upgrades from upgrades below
	 * @param upgrades - Array of 6 + slots avalible for that side, contains all upgrades for the chosen side
	 * @param chest    - The source inventory
	 * @param myStack  - The stack the upgrade itself is in, (For loading data)
	 * @param inv      - array of 6 Container contains all inventorys around this block
	 */
	void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv);

	boolean isBlackListItemOK(ItemStack itemStack, ItemStack myStack);

	boolean isFilter();

	int isWhitelistItemOK(ItemStack itemStack, ItemStack myStack);

	boolean isWhiteListMode();
}
