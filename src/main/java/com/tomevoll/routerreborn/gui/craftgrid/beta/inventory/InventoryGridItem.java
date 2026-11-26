package com.tomevoll.routerreborn.gui.craftgrid.beta.inventory;

import java.util.ArrayList;
import java.util.List;

import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class InventoryGridItem implements Container {

    List<GridItem>  slot    = new ArrayList<GridItem>();
    private boolean isDirty = false;

    public void addAll(List<GridItem> items) {
        slot.clear();
        slot.addAll(items);
    }

    public void add(GridItem item) {
        slot.add(item);
    }

    @Override
    public void clear() {
        slot.clear();
    }

    public GridItem getGridItem(int index) {
        return index >= slot.size() ? null : slot.get(index);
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
        return index < slot.size() ? slot.get(index).getItem() : ItemStack.EMPTY;
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        return slot.get(index).extractItem(count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return slot.get(index).removeStack();
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        slot.get(index).setCarried(stack);
    }

    @Override
    public void setChanged() {
        this.dirtyData = true;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    public boolean isDirty() {
        return this.dirtyData;
    }

}
