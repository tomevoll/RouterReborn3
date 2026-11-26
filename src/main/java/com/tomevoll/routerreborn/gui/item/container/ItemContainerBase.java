package com.tomevoll.routerreborn.gui.item.container;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.slots.GuiSlot;
import com.tomevoll.routerreborn.gui.item.modules.ItemInventory;
import com.tomevoll.routerreborn.items.ItemChestUpgradeBase;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class ItemContainerBase extends AbstractContainerMenu {

	AbstractContainerMenu					inventory;
	int							myIndex	= 0;
	public ItemChestUpgradeBase	myItem;
	public ItemStack			myItemStack;
	Inventory				pinv;

	public ItemContainerBase(int id, BlockPos pos, Level world, Inventory inv, ItemStack me) {
		super(ModBlocks.ITEM_CONTAINER, id);
		this.myItemStack = me;
		this.myItem = (ItemChestUpgradeBase) this.myItemStack.getItem();
		this.inventory = new ItemInventory(me);
		this.myIndex = inv.selected;
		this.pinv = inv;
		int			i		= 58;

		final int	index	= 0;
		// upgrade slots
		for (int k = 0; k < 9; ++k)
			this.addSlot(new GuiSlot(this.inventory, k + index, 8 + k * 18, i));

		// player slots
		i = 87;
		for (int l = 0; l < 3; ++l)
			for (int k = 0; k < 9; ++k)
				this.addSlot(new GuiSlot(inv, k + l * 9 + 9, 8 + k * 18, l * 18 + i).showTitle());

		// player slots Hotbar
		i = 143;
		for (int i1 = 0; i1 < 9; ++i1)
			this.addSlot(new GuiSlot(inv, i1, 8 + i1 * 18, i).showTitle());

	}

	@Override
	public boolean stillValid(Player playerIn) {
		return true;
	}

	public void onNetworkMessage(int id, int value, String senderModule) {
		this.myItem.setValue(id, value, this.myItemStack, senderModule);
	}

	@Override
	public ItemStack clicked(int slot, int dragType, ClickType clickTypeIn, Player player) {

		if (slot >= 0 && ItemStack.tagMatches(this.getSlot(slot).getItem(), this.myItemStack))
			return ItemStack.EMPTY;
		return super.clicked(slot, dragType, clickTypeIn, player);
	}

	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		try {

			// if last machine slot is 17, endInv is 18
			final int	playerStart	= this.inventory.getContainerSize();
			final int	playerEnd	= 35 + playerStart;					// 53 = 17 + 36
			// player is 18 to 53
			// TILE is [0, 17]

			if (ItemStack.tagMatches(this.getSlot(index).getItem(), this.myItemStack) || this.myIndex == (index - 27) - this.inventory.getContainerSize())
				return ItemStack.EMPTY;

			ItemStack	itemstack	= ItemStack.EMPTY;
			final Slot	slot		= this.getSlot(index);
			if (slot != null && slot.hasItem()) {
				final ItemStack stack = slot.getItem();
				itemstack = stack.copy();
				if (index > playerEnd || index < playerStart) {
					if (!this.moveItemStackTo(stack, playerEnd - 8, playerEnd + 1, false))
						if (!this.moveItemStackTo(stack, playerStart, playerEnd + 1, false))
							return ItemStack.EMPTY;

				} else if ((index <= playerEnd && index >= playerStart) && !this.moveItemStackTo(stack, 0, 9, false))
					return ItemStack.EMPTY;
				if (stack.isEmpty())
					slot.set(ItemStack.EMPTY);
				else
					slot.setChanged();
				if (stack.getCount() == itemstack.getCount())
					return ItemStack.EMPTY;
				slot.onTake(playerIn, itemstack);
			}
			this.pinv.setChanged();
			this.inventory.setChanged();
			return itemstack;
		} catch (final Exception e) {
			// ModCyclic.LOGGER.error("Shift click error", e);
			return ItemStack.EMPTY;
		}
	}

}
