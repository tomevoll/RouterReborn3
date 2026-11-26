package com.tomevoll.routerreborn.gui.craftgrid.beta;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public class GridItem {
	int				inventoryIndex;
	private boolean	isDirty		= true;

	SLOT_TYPE		type		= SLOT_TYPE.TAB_INVENTORY;
	ItemStack		stack		= ItemStack.EMPTY;
	ItemStack		lockedItem	= ItemStack.EMPTY;
	int				maxStacks	= 1;
	boolean			isLocked	= false;

	public int getMaxStacks() {
		return maxStacks;
	}

	enum SLOT_TYPE {
		INVENTORY(0), CRAFTING(1);

		private int value;

		SLOT_TYPE(int i) {
			this.value = i;
		}

		public int toInt() {
			return this.value;
		}

		static SLOT_TYPE fromRgb(int val) {
			return SLOT_TYPE.values()[val];
		}

	}

	public ItemStack removeStack() {
		ItemStack toRet = stack;
		stack = ItemStack.EMPTY;
		this.setChanged();
		return toRet;
	}

	public ItemStack extractItem(int count) {
		if (this.inventoryIndex == -1)
			return ItemStack.EMPTY;

		int			toExtract	= Math.min(count, this.stack.getCount());
		ItemStack	toRet		= this.stack.split(toExtract);
		this.setChanged();
		return toRet;
	}

	public boolean checkStackSame(ItemStack stack) {
		return ItemStack.tagMatches(stack, isLocked ? lockedItem : this.stack) && ItemStack.isSame(stack, isLocked ? lockedItem : this.stack);
	}

	public ItemStack insertItem(ItemStack stack) {

		if (this.inventoryIndex == -1)
			return stack;

		if (this.stack.isEmpty() && !isLocked) {
			this.stack = stack;
			this.setChanged();
			return ItemStack.EMPTY;
		}
		if (this.stack.isEmpty() && this.isLocked) {
			if (checkStackSame(stack)) {
				this.stack = stack;
				this.setChanged();
				return ItemStack.EMPTY;
			}
		}

		if (!this.stack.isEmpty() && checkStackSame(stack)) {
			int toGrow = Math.min((this.maxStacks * this.stack.getMaxStackSize()) - this.stack.getCount(), stack.getCount());
			this.stack.grow(toGrow);
			stack.shrink(toGrow);
			return stack;
		}
		return stack;
	}


	public static  GridItem fromNBT(CompoundTag nbt)
	{
		SLOT_TYPE type = SLOT_TYPE.fromRgb(nbt.getInt("slot_type"));
		int inventoryIndex = nbt.getInt("index");
		int maxStacks = nbt.getInt("maxStacks");
		ItemStack stack = ItemStack.read(nbt.getCompound("stack"));
		int itemCount = nbt.getInt("itemCount");
		stack.setCount(itemCount);
		ItemStack lockedItem = ItemStack.read(nbt.getCompound("lockedItem"));
		boolean isLocked = nbt.getBoolean("isLocked");
		GridItem grid = new GridItem(type,inventoryIndex,maxStacks,isLocked,stack,lockedItem);
		grid.updateFromNBT(nbt);
		return grid;
	}

	public void updateFromNBT(CompoundTag nbt) {
		type = SLOT_TYPE.fromRgb(nbt.getInt("slot_type"));
		inventoryIndex = nbt.getInt("index");
		maxStacks = nbt.getInt("maxStacks");
		stack = ItemStack.read(nbt.getCompound("stack"));
		int itemCount = nbt.getInt("itemCount");
		stack.setCount(itemCount);
		lockedItem = ItemStack.read(nbt.getCompound("lockedItem"));
		isLocked = nbt.getBoolean("isLocked");
	}

	public CompoundTag save(CompoundTag nbt) {
		nbt.putInt("slot_type", type.toInt());
		nbt.putInt("index", inventoryIndex);
		nbt.putInt("maxStacks", maxStacks);
		ItemStack s = stack.copy();
		nbt.putInt("itemCount", s.getCount());
		s.setCount(1);
		CompoundTag stackNbt = new CompoundTag();
		stackNbt = s.write(stackNbt);

		nbt.put("stack", stackNbt);

		stackNbt = new CompoundTag();
		stackNbt = lockedItem.write(stackNbt);
		nbt.put("lockedItem", stackNbt);

		nbt.putBoolean("isLocked",isLocked);
		return nbt;
	}

	// visible "slot" should be able to keep a list of SpecialSlots to combine the items of same type
	// logic for adding removing items should be in the visible slot, easy sync would be good

	public GridItem(SLOT_TYPE type, int index, int maxStacks, boolean locked, ItemStack stack, ItemStack lockedItem) {
		this.type = type;
		this.inventoryIndex = index;
		this.maxStacks = maxStacks;
		this.isLocked = locked;

		this.lockedItem = lockedItem.copy();
//			lockedItem.setCount(1);

		this.stack = stack.copy();
	}

	public void setCarried(ItemStack stack) {
		if (!this.stack.equals(stack, false))
			this.setChanged();
		this.stack = stack;

	}

	private void setChanged() {
		this.dirtyData = true;
	}

	public boolean isDirty() {
		return this.dirtyData;
	}

	public void clearDirty() {
		this.dirtyData = false;
	}

	public ItemStack getItem() {
		return this.stack;
	}

	public int getInventoryIndex() {
		return this.inventoryIndex;
	}
	public void setInventoryIndex(int val) {this.inventoryIndex = val;}

	public void setMaxStacks(int maxSize) {
		this.maxStacks = maxSize;
	}

	public boolean isEmpty() {
		if (this.isLocked)
			return false;

		return this.stack.isEmpty();
	}


}
