package com.tomevoll.routerreborn.gui.item.container;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;

/**
 * Crafting table menu opened from the "craft on a stick" item. It is a vanilla {@link CraftingMenu} (menu type
 * CRAFTING, so the client uses the vanilla crafting screen and recipe book) that stays valid without a crafting table
 * block nearby. On close the grid goes back into the player's inventory like vanilla (the old version dropped it).
 */
public class WorkBenchContainerItem extends CraftingMenu {

	public WorkBenchContainerItem(int id, Inventory playerInventory) {
		this(id, playerInventory, ContainerLevelAccess.NULL);
	}

	public WorkBenchContainerItem(int id, Inventory playerInventory, ContainerLevelAccess access) {
		super(id, playerInventory, access);
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}
}
