package com.tomevoll.routerreborn.gui.block.slots;

import com.tomevoll.routerreborn.gui.block.IFakeInventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class GuiFakeSlotFakeInventory extends GuiSlot {
	/*
	 * private void increaseStack(int amount) { ItemStack me = this.getItem(); if (me != null) { int s = me.getCount() + amount; me.setCount(s <= me.getMaxStackSize() ? s : me.getMaxStackSize()); set(me.copy()); } }
	 */
	public static boolean isStacksEqual(ItemStack stackIn1, ItemStack stackIn2, boolean ignoreSize) {
		if (stackIn1.isEmpty() && stackIn2.isEmpty())
			return true;
		if (stackIn1.isEmpty() || stackIn2.isEmpty())
			return false;
		if (ignoreSize)
			return ItemStack.matches(stackIn1.copy().split(1), stackIn2.copy().split(1));
		else
			return ItemStack.matches(stackIn1.copy(), stackIn2.copy());

	}

	/**
	 * The inventory we want to extract a slot from.
	 */
	public final IFakeInventory	inventory;
	private int					side	= -1;
	/**
	 * The index of the slot in the inventory.
	 */
	private final int			slotIndex;

	/**
	 * the id of the slot(also the index in the inventory arraylist)
	 */
	public int					slotNumber;

	public GuiFakeSlotFakeInventory(IFakeInventory inventoryIn, int index, int xPosition, int yPosition, int side) {
		super(null, index, xPosition, yPosition);
		this.inventory = inventoryIn;
		this.slot = index;
		this.direction = side;
	}

	/**
	 * Return whether this slot's stack can be taken from this slot.
	 */
	@Override
	public boolean mayPickup(Player playerIn) {

		return true; // this.isVisible();
	}

	/**
	 * Decrease the size of the stack in slot (first int arg) by the amount of the second int arg. Returns the new stack.
	 */
	@Override
	public ItemStack decrStackSize(int amount) {
		return this.inventory.decrStackSize(this.slot, amount, this.direction);

		// return null;
	}

	/**
	 * Returns if this slot contains a stack.
	 */
	@Override
	public boolean hasItem() {
		return !this.getItem().isEmpty();
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return this.getMaxStackSize();
	}

	/**
	 * Retrieves the index in the inventory for this slot, this value should typically not be used, but can be useful for some occasions.
	 *
	 * @return Index in associated inventory for this slot.
	 */
	@Override
	public int getFilterFlag() {
		/** The index of the slot in the inventory. */
		return this.slot;
	}

	/**
	 * Returns the maximum stack size for a given slot (usually the same as getMaxStackSize(), but 1 in the case of armor slots)
	 */
	@Override
	public int getMaxStackSize() {
		return 64;
	}

	/**
	 * Helper fnct to get the stack in the slot.
	 */
	@Override
	public ItemStack getItem() {
		return this.inventory.getItem(this.slot, this.direction);
	}

	/**
	 * returns true if the slot exists in the given inventory and location
	 */
	public boolean isHere(IFakeInventory inv, int slotIn) {
		return inv == this.inventory && slotIn == this.slot;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		final ItemStack its = this.getItem();

		// if(!this.isVisible()) return false;

		/*
		 * if (!its.isEmpty()) { if (isStacksEqual(stack, its, true)) if (!stack.isEmpty()) increaseStack(1);
		 * 
		 * } else { this.inventory.setItem(this.slot, stack.copy(), this.direction); }
		 */
		return (isStacksEqual(stack, its, true) || this.getItem().isEmpty());

	}

	@Override
	protected void onCrafting(ItemStack stack) {

	}

	@Override
	protected void onCrafting(ItemStack stack, int amount) {

	}

	@Override
	public void onQuickCraft(ItemStack oldStackIn, ItemStack newStackIn) {
		if (oldStackIn != null && newStackIn != null)
			if (oldStackIn.getItem() == newStackIn.getItem()) {
				final int i = newStackIn.getCount() - oldStackIn.getCount();

				if (i > 0)
					this.onCrafting(oldStackIn, i);
			}
	}

	/**
	 * Called when the stack in a Slot changes
	 */
	@Override
	public void setChanged() {
		this.inventory.setChanged(this.direction);
	}

	@Override
	public ItemStack onTake(Player thePlayer, ItemStack stack) {
		this.inventory.setItem(this.slot, ItemStack.EMPTY, this.direction);
		return stack;
	}

	@Override
	public void set(ItemStack stack) {

		this.inventory.setItem(this.slot, stack, this.direction);
	}

	public void setSide(int side) {
		this.direction = side;
	}

}
