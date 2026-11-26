package com.tomevoll.routerreborn.gui.block.slots;

import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.framework.ModuleSlot;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Slot backed by one side of an {@link IFakeInventory} (filter slots, the router's in/out slot...). Only accepts the
 * same item as already in the slot (or anything when empty); taking from it clears the whole slot.
 */
public class GuiFakeSlotFakeInventory extends ModuleSlot {
	public static boolean isStacksEqual(ItemStack a, ItemStack b, boolean ignoreSize) {
		if (a.isEmpty() && b.isEmpty())
			return true;
		if (a.isEmpty() || b.isEmpty())
			return false;
		return ignoreSize ? ItemStack.isSameItemSameComponents(a, b) : ItemStack.matches(a, b);
	}

	public final IFakeInventory inventory;

	public GuiFakeSlotFakeInventory(IFakeInventory inventory, int index, int x, int y, int side) {
		super(new SideContainer(inventory, side), index, x, y);
		this.inventory = inventory;
	}

	public int getSide() {
		return ((SideContainer) this.container).side;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		if (!this.isActive())
			return false;
		final ItemStack its = this.getItem();
		return isStacksEqual(stack, its, true) || its.isEmpty();
	}

	@Override
	public boolean mayPickup(Player player) {
		return this.isActive();
	}

	@Override
	public int getMaxStackSize() {
		return 64;
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return 64;
	}

	@Override
	public void onTake(Player player, ItemStack stack) {
		this.inventory.setItem(this.getContainerSlot(), ItemStack.EMPTY, this.getSide());
		super.onTake(player, stack);
	}

	public boolean isHere(IFakeInventory inv, int slotIn) {
		return inv == this.inventory && slotIn == this.getContainerSlot();
	}

	/** Adapts one side of an {@link IFakeInventory} to a vanilla {@link Container}. */
	private static final class SideContainer implements Container {
		final IFakeInventory	inv;
		final int				side;

		SideContainer(IFakeInventory inv, int side) {
			this.inv = inv;
			this.side = side;
		}

		@Override
		public int getContainerSize() {
			return this.inv.getContainerSize(this.side);
		}

		@Override
		public boolean isEmpty() {
			for (int i = 0; i < this.getContainerSize(); i++)
				if (!this.getItem(i).isEmpty())
					return false;
			return true;
		}

		@Override
		public ItemStack getItem(int slot) {
			final ItemStack s = this.inv.getItem(slot, this.side);
			return s == null ? ItemStack.EMPTY : s;
		}

		@Override
		public ItemStack removeItem(int slot, int count) {
			final ItemStack s = this.inv.decrStackSize(slot, count, this.side);
			return s == null ? ItemStack.EMPTY : s;
		}

		@Override
		public ItemStack removeItemNoUpdate(int slot) {
			final ItemStack s = this.inv.removeItemNoUpdate(slot, this.side);
			return s == null ? ItemStack.EMPTY : s;
		}

		@Override
		public void setItem(int slot, ItemStack stack) {
			this.inv.setItem(slot, stack, this.side);
		}

		@Override
		public int getMaxStackSize() {
			return 64;
		}

		@Override
		public void setChanged() {
			this.inv.setChanged(this.side);
		}

		@Override
		public boolean stillValid(Player player) {
			return true;
		}

		@Override
		public void clearContent() {
		}
	}
}
