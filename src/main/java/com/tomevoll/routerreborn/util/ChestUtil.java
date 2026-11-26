package com.tomevoll.routerreborn.util;

import com.tomevoll.routerreborn.iface.IChestUpgrade;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

public class ChestUtil {

	/** false if any upgrade in the list blacklists the item. */
	public static boolean checkBlackFilterInternal(ItemStack item, ItemStack[] list) {
		for (final ItemStack itemStack : list)
			if (!itemStack.isEmpty() && itemStack.getItem() instanceof IChestUpgrade upg && !upg.isBlackListItemOK(item, itemStack))
				return false;
		return true;
	}

	/** Whitelist and blacklist check over all upgrades in the list. */
	public static boolean checkFilter(ItemStack item, ItemStack[] list) {
		return checkWhiteFilterInternal(item, list) != 0 && checkBlackFilterInternal(item, list);
	}

	/** -1 = no whitelist filter present, 1 = allowed by a whitelist, 0 = not on any whitelist. */
	public static int checkWhiteFilterInternal(ItemStack item, ItemStack[] list) {
		boolean hasfilter = false;
		for (final ItemStack itemStack : list)
			if (!itemStack.isEmpty() && itemStack.getItem() instanceof IChestUpgrade upg) {
				final int r = upg.isWhitelistItemOK(item, itemStack);
				if (r == 1)
					return 1;
				if (r == 0)
					hasfilter = true;
			}
		return hasfilter ? 0 : -1;
	}

	public static boolean moveFromItemHandler(IItemHandler source, Container target, ItemStack[] upgrades) {
		if (source.getSlots() <= 0)
			return false;

		final int targetSize = target.getContainerSize();
		for (int i = 0; i < targetSize; i++) {
			final ItemStack stack = target.getItem(i);
			if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize())
				for (int indx = 0; indx < source.getSlots(); indx++) {
					final ItemStack s = source.getStackInSlot(indx);
					if (s.isEmpty() || !checkFilter(s, upgrades))
						continue;

					final ItemStack src = source.extractItem(indx, s.getCount(), true);
					if (!src.isEmpty()) {
						final ItemStack ret = tryInsertStackToSlot(src.copy(), target, i);
						if (ret.isEmpty() || ret.getCount() < src.getCount()) {
							source.extractItem(indx, src.getCount() - ret.getCount(), false);
							return true;
						}
					}
				}
		}
		return false;
	}

	public static boolean moveToItemHandler(Container source, IItemHandler target, ItemStack[] upgrades) {
		if (source.getContainerSize() <= 0)
			return false;

		final int targetSize = target.getSlots();
		for (int i = 0; i < targetSize; i++) {
			final ItemStack stack = target.getStackInSlot(i);
			if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize())
				for (int indx = 0; indx < source.getContainerSize(); indx++) {
					final ItemStack s = source.getItem(indx);
					if (s.isEmpty() || !checkFilter(s, upgrades))
						continue;

					final ItemStack ret = target.insertItem(i, s, false);
					if (ret.isEmpty() || ret.getCount() < s.getCount()) {
						source.setItem(indx, ret);
						source.setChanged();
						return true;
					}
				}
		}
		return false;
	}

	public static ItemStack tryInsertStackToSlot(ItemStack s, Container target, int slot) {
		final ItemStack stack = target.getItem(slot);

		if (!stack.isEmpty()) {
			final int max = Math.min(s.getCount(), stack.getMaxStackSize() - stack.getCount());
			if (max > 0 && ItemStack.isSameItemSameComponents(s, stack) && target.canPlaceItem(slot, s)) {
				final ItemStack merged = stack.copy();
				merged.grow(max);
				s.shrink(max);
				target.setItem(slot, merged);
				target.setChanged();
				return s.isEmpty() ? ItemStack.EMPTY : s.copy();
			}
		} else if (target.canPlaceItem(slot, s)) {
			final ItemStack tmp = s.copy();
			if (tmp.getCount() > tmp.getMaxStackSize())
				tmp.setCount(tmp.getMaxStackSize());
			s.shrink(tmp.getCount());
			target.setItem(slot, tmp);
			target.setChanged();
			return s.isEmpty() ? ItemStack.EMPTY : s;
		}
		return s;
	}

}
