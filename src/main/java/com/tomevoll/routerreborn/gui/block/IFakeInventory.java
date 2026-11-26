package com.tomevoll.routerreborn.gui.block;

import net.minecraft.world.item.ItemStack;

/**
 * Created by zyberwax on 30.03.2016.
 */
public interface IFakeInventory {

	/**
	 * Removes up to a specified number of items from an inventory slot and returns them in a new stack.
	 */
	ItemStack decrStackSize(int index, int count, int side);

	int getGuiValueOf(int par, int side);

	/**
	 * Returns the maximum stack size for a inventory slot. Seems to always be 64, possibly will be extended.
	 */
	int getMaxStackSize(int side);

	/**
	 * Returns the number of slots in the inventory.
	 */
	int getContainerSize(int side);

	/**
	 * Returns the stack in the given slot.
	 */
	ItemStack getItem(int index, int side);

	void setChanged(int side);

	/**
	 * Removes a stack from the given slot and returns it.
	 */
	ItemStack removeItemNoUpdate(int index, int side);

	/**
	 * Sets the given item stack to the specified slot in the inventory (can be crafting or armor sections).
	 */
	void setItem(int index, ItemStack stack, int side);

	void setValue(int id, int value, int side);

}
