package com.tomevoll.routerreborn.gui.craftgrid.beta.inventory;

import java.util.ArrayList;
import java.util.List;

import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The page of {@link GridItem}s currently visible in the storage view (entries may be null for empty cells). */
public class InventoryGridItem implements Container {

	List<GridItem>	slot	= new ArrayList<GridItem>();
	private boolean	isDirty	= false;

	public void addAll(List<GridItem> items) {
		slot.clear();
		slot.addAll(items);
	}

	public void add(GridItem item) {
		slot.add(item);
	}

	@Override
	public void clearContent() {
		slot.clear();
	}

	public GridItem getGridItem(int index) {
		return index < 0 || index >= slot.size() ? null : slot.get(index);
	}

	public void setGridItem(int index, GridItem item) {
		if (index < slot.size())
			slot.set(index, item);
		else
			slot.add(item);
	}

	@Override
	public int getContainerSize() {
		return slot.size();
	}

	@Override
	public boolean isEmpty() {
		return slot.isEmpty();
	}

	@Override
	public ItemStack getItem(int index) {
		final GridItem g = getGridItem(index);
		return g == null ? ItemStack.EMPTY : g.getStack();
	}

	@Override
	public ItemStack removeItem(int index, int count) {
		final GridItem g = getGridItem(index);
		return g == null ? ItemStack.EMPTY : g.extractItem(count);
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		final GridItem g = getGridItem(index);
		return g == null ? ItemStack.EMPTY : g.removeStack();
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		final GridItem g = getGridItem(index);
		if (g != null)
			g.setItemStack(stack);
	}

	@Override
	public void setChanged() {
		this.isDirty = true;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	public boolean isDirty() {
		return this.isDirty;
	}
}
