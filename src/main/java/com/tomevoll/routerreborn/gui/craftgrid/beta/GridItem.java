package com.tomevoll.routerreborn.gui.craftgrid.beta;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/**
 * One entry of the storage terminal: a single storage node (barrel) of the network with its contents. The stack can
 * hold far more than a normal stack (barrel capacity), so its count is sent separately over the wire.
 */
public class GridItem {
	int				inventoryIndex;
	private boolean	isDirty		= true;

	SLOT_TYPE		type		= SLOT_TYPE.INVENTORY;
	ItemStack		stack		= ItemStack.EMPTY;
	ItemStack		lockedItem	= ItemStack.EMPTY;
	int				maxStacks	= 1;
	boolean			isLocked	= false;

	public int getMaxStacks() {
		return maxStacks;
	}

	public enum SLOT_TYPE {
		INVENTORY(0), CRAFTING(1);

		private final int value;

		SLOT_TYPE(int i) {
			this.value = i;
		}

		public int toInt() {
			return this.value;
		}

		static SLOT_TYPE fromInt(int val) {
			return val >= 0 && val < values().length ? values()[val] : INVENTORY;
		}
	}

	// visible "slot" should be able to keep a list of SpecialSlots to combine the items of same type
	// logic for adding removing items should be in the visible slot, easy sync would be good

	public GridItem(SLOT_TYPE type, int index, int maxStacks, boolean locked, ItemStack stack, ItemStack lockedItem) {
		this.type = type;
		this.inventoryIndex = index;
		this.maxStacks = maxStacks;
		this.isLocked = locked;
		this.lockedItem = lockedItem.copy();
		this.stack = stack.copy();
	}

	public ItemStack removeStack() {
		final ItemStack toRet = stack;
		stack = ItemStack.EMPTY;
		this.markDirty();
		return toRet;
	}

	public ItemStack extractItem(int count) {
		if (this.inventoryIndex == -1)
			return ItemStack.EMPTY;

		final int toExtract = Math.min(count, this.stack.getCount());
		final ItemStack toRet = this.stack.split(toExtract);
		this.markDirty();
		return toRet;
	}

	public boolean checkStackSame(ItemStack stack) {
		return ItemStack.isSameItemSameComponents(stack, isLocked ? lockedItem : this.stack);
	}

	public ItemStack insertItem(ItemStack stack) {
		if (this.inventoryIndex == -1)
			return stack;

		if (this.stack.isEmpty() && !isLocked) {
			this.stack = stack;
			this.markDirty();
			return ItemStack.EMPTY;
		}
		if (this.stack.isEmpty() && this.isLocked) {
			if (checkStackSame(stack)) {
				this.stack = stack;
				this.markDirty();
				return ItemStack.EMPTY;
			}
		}

		if (!this.stack.isEmpty() && checkStackSame(stack)) {
			final int toGrow = Math.max(0, Math.min((this.maxStacks * this.stack.getMaxStackSize()) - this.stack.getCount(), stack.getCount()));
			this.stack.grow(toGrow);
			stack.shrink(toGrow);
			return stack;
		}
		return stack;
	}

	/** Network form (replaces the old NBT form). The count is written as an int next to a count-1 stack. */
	public static GridItem read(RegistryFriendlyByteBuf buf) {
		final SLOT_TYPE type = SLOT_TYPE.fromInt(buf.readVarInt());
		final int inventoryIndex = buf.readVarInt();
		final int maxStacks = buf.readVarInt();
		final int itemCount = buf.readVarInt();
		final ItemStack stack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
		final ItemStack lockedItem = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
		final boolean isLocked = buf.readBoolean();
		final GridItem grid = new GridItem(type, inventoryIndex, maxStacks, isLocked, ItemStack.EMPTY, lockedItem);
		grid.stack = itemCount > 0 ? stack.copyWithCount(itemCount) : ItemStack.EMPTY;
		return grid;
	}

	public void write(RegistryFriendlyByteBuf buf) {
		buf.writeVarInt(type.toInt());
		buf.writeVarInt(inventoryIndex);
		buf.writeVarInt(maxStacks);
		buf.writeVarInt(stack.isEmpty() ? 0 : stack.getCount());
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, lockedItem.isEmpty() ? ItemStack.EMPTY : lockedItem.copyWithCount(1));
		buf.writeBoolean(isLocked);
	}

	public void setItemStack(ItemStack stack) {
		if (!ItemStack.matches(this.stack, stack))
			this.markDirty();
		this.stack = stack;
	}

	private void markDirty() {
		this.isDirty = true;
	}

	public boolean isDirty() {
		return this.isDirty;
	}

	public void clearDirty() {
		this.isDirty = false;
	}

	public ItemStack getStack() {
		return this.stack;
	}

	public int getInventoryIndex() {
		return this.inventoryIndex;
	}

	public void setInventoryIndex(int val) {
		this.inventoryIndex = val;
	}

	public void setMaxStacks(int maxSize) {
		this.maxStacks = maxSize;
	}

	public boolean isEmpty() {
		if (this.isLocked)
			return false;

		return this.stack.isEmpty();
	}

	/** True if anything the client shows differs (used by the server to decide which entries to resend). */
	boolean differsFrom(GridItem o) {
		return maxStacks != o.maxStacks || isLocked != o.isLocked || inventoryIndex != o.inventoryIndex
				|| !ItemStack.matches(stack, o.stack) || !ItemStack.matches(lockedItem, o.lockedItem);
	}
}
