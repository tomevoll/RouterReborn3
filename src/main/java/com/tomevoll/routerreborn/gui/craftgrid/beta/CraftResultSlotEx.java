package com.tomevoll.routerreborn.gui.craftgrid.beta;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;

/** Crafting result slot of the storage terminal; tells the menu when something was crafted. */
public class CraftResultSlotEx extends ResultSlot {
	final ContainerGridBase	grid;
	private final Player	player;

	public CraftResultSlotEx(Player player, CraftingContainer craftingInventory, Container inventoryIn, int slotIndex, int xPosition, int yPosition, ContainerGridBase grid) {
		super(player, craftingInventory, inventoryIn, slotIndex, xPosition, yPosition);
		this.grid = grid;
		this.player = player;
	}

	/** After the ingredients are used up, refill emptied grid slots (player inventory first, then storage). */
	@Override
	public void onTake(Player player, ItemStack carried) {
		final ItemStack[] before = this.grid.snapshotGrid();
		super.onTake(player, carried);
		this.grid.refillGrid(before, player);
	}

	@Override
	protected void checkTakeAchievements(ItemStack stack) {
		super.checkTakeAchievements(stack);
		grid.onCraftin(this.player);
	}
}
