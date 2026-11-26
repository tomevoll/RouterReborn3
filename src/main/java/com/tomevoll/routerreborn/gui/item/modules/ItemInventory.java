package com.tomevoll.routerreborn.gui.item.modules;

import java.util.function.Supplier;

import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.items.ItemChestUpgradeBase;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The 9 slots of a chest upgrade's item GUI, stored on the held upgrade stack (see
 * {@link ItemChestUpgradeBase#getSlots}/{@link ItemChestUpgradeBase#setSlots}). Every change is written back at once.
 */
public class ItemInventory implements Container {

	public static final int					INV_SIZE	= 9;
	public static final int					SLOTS_Y		= 58;

	private final Supplier<ItemStack>		stack;
	private final NonNullList<ItemStack>	inventory	= NonNullList.withSize(INV_SIZE, ItemStack.EMPTY);

	public ItemInventory(Supplier<ItemStack> stack) {
		this.stack = stack;
		final ItemStack[] stored = ItemChestUpgradeBase.getSlots(stack.get());
		for (int i = 0; i < INV_SIZE; i++)
			this.inventory.set(i, stored[i]);
	}

	/** Adds the 9 slots in the row the old item GUI used. */
	public void addSlots(ModuleSetup s) {
		for (int k = 0; k < INV_SIZE; ++k)
			s.slot(this, k, 8 + k * 18, SLOTS_Y);
	}

	@Override
	public int getContainerSize() {
		return INV_SIZE;
	}

	@Override
	public boolean isEmpty() {
		for (final ItemStack s : this.inventory)
			if (!s.isEmpty())
				return false;
		return true;
	}

	@Override
	public ItemStack getItem(int index) {
		return this.inventory.get(index);
	}

	@Override
	public ItemStack removeItem(int index, int count) {
		final ItemStack ret = ContainerHelper.removeItem(this.inventory, index, count);
		if (!ret.isEmpty())
			this.setChanged();
		return ret;
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		final ItemStack ret = ContainerHelper.takeItem(this.inventory, index);
		this.setChanged();
		return ret;
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		this.inventory.set(index, stack);
		this.setChanged();
	}

	/** An upgrade can't be put into itself (or another upgrade holding the same settings). */
	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		return stack != this.stack.get();
	}

	@Override
	public void setChanged() {
		final ItemStack s = this.stack.get();
		if (s.getItem() instanceof ItemChestUpgradeBase)
			ItemChestUpgradeBase.setSlots(s, this.inventory);
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		for (int i = 0; i < INV_SIZE; i++)
			this.inventory.set(i, ItemStack.EMPTY);
		this.setChanged();
	}
}
