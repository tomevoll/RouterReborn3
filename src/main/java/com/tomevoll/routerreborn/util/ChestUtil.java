package com.tomevoll.routerreborn.util;

import com.tomevoll.routerreborn.iface.IChestUpgrade;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

public class ChestUtil {

	public static boolean checkBlackFilterInternal(ItemStack item, ItemStack[] list) {
		for (final ItemStack itemStack : list)
			if (!itemStack.isEmpty()) {
				final Item it = itemStack.getItem();
				if (it instanceof IChestUpgrade) {
					final IChestUpgrade	upg	= (IChestUpgrade) it;
					final boolean		r	= upg.isBlackListItemOK(item, itemStack);
					if (!r)
						return false;
				}

			}
		return true;
	}

	public static boolean checkFilter(ItemStack item, ItemStack[] list) {
		boolean	whitelist	= true;
		boolean	blacklist	= true;
		for (final ItemStack itemStack : list)
			if (!itemStack.isEmpty()) {
				final Item it = itemStack.getItem();
				if (it instanceof IChestUpgrade) {
					final IChestUpgrade	upg	= (IChestUpgrade) it;
					final int			r	= upg.isWhitelistItemOK(item, itemStack);
					if (r > -1) {

						if (r == 1) // is allowed
						{
							whitelist = true;
							break;
						}

						if (r == 0)
							whitelist = false;
					}
				}

			}
		if (whitelist == true)
			for (final ItemStack itemStack : list)
				if (!itemStack.isEmpty()) {
					final Item it = itemStack.getItem();
					if (it instanceof IChestUpgrade) {
						final IChestUpgrade	upg	= (IChestUpgrade) it;
						final boolean		r	= upg.isBlackListItemOK(item, itemStack);
						if (!r) {
							blacklist = false;
							break;
						}
					}

				}

		return whitelist == true && blacklist == true;
	}

	public static int checkWhiteFilterInternal(ItemStack item, ItemStack[] list) {
		boolean	whitelist	= true;
		boolean	hasfilter	= false;
		for (final ItemStack itemStack : list)
			if (!itemStack.isEmpty()) {
				final Item it = itemStack.getItem();
				if (it instanceof IChestUpgrade) {
					final IChestUpgrade	upg	= (IChestUpgrade) it;
					final int			r	= upg.isWhitelistItemOK(item, itemStack);
					if (r > -1) {

						if (r == 1) // is allowed
						{
							hasfilter = true;
							whitelist = true;
							break;
						}

						if (r == 0) // not allowed
						{
							hasfilter = true;
							whitelist = false;
						}
					}
				}

			}

		if (!hasfilter)
			return -1;
		return whitelist == false ? 0 : 1;

	}

	public static boolean moveFromItemHandler(IItemHandler source, Container target, ItemStack[] upgrades) {
		final int size = source.getSlots();
		if (size <= 0)
			return false;

		final int targetSize = target.getContainerSize();
		if (targetSize <= 0)
			return false;

		for (int i = 0; i < targetSize; i++) {
			final ItemStack stack = target.getItem(i);
			if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize())
				for (int indx = 0; indx < source.getSlots(); indx++) {

					final ItemStack	ss	= source.getItem(indx);
					final ItemStack	s	= ss.isEmpty() ? ItemStack.EMPTY : ss.copy();

					if (!s.isEmpty() && s.getCount() > 0)
						if (checkFilter(s, upgrades)) {

							// if(tmp.stackSize > tmp.getMaxStackSize()) tmp.stackSize = tmp.getMaxStackSize();
							final ItemStack src = source.extractItem(indx, s.getCount(), true);
							if (!src.isEmpty()) {

								final ItemStack ret = tryInsertStackToSlot(src.copy(), target, i);

								if (ret.isEmpty() || ret.getCount() < src.getCount()) {
									source.extractItem(indx, ret.isEmpty() ? src.getCount() : src.getCount() - ret.getCount(), false);

									if (!source.getItem(indx).isEmpty() && source.getItem(indx).getCount() <= 0)
										source.insertItem(indx, ItemStack.EMPTY, false);

									return true;
								}
							}

						}

				}
		}
		return false;
	}

	public static boolean moveToItemHandler(Container source, IItemHandler target, ItemStack[] upgrades) {
		final int size = source.getContainerSize();
		if (size <= 0)
			return false;

		final int targetSize = target.getSlots();
		if (targetSize <= 0)
			return false;

		for (int i = 0; i < targetSize; i++) {
			final ItemStack stack = target.getItem(i);
			if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize())
				for (int indx = 0; indx < source.getContainerSize(); indx++) {

					final ItemStack s = source.getItem(indx);

					if (!s.isEmpty())
						if (checkFilter(s, upgrades)) {

							// if(tmp.stackSize > tmp.getMaxStackSize()) tmp.stackSize = tmp.getMaxStackSize();
							final ItemStack ret = target.insertItem(i, s, false);

							if (ret.isEmpty() || ret.getCount() < s.getCount()) {
								source.setItem(indx, ret);
								return true;
							}

						}

				}
		}
		return false;
	}

	public static ItemStack tryInsertStackToSlot(ItemStack s, Container target, int slot) {
		final ItemStack stack = target.getItem(slot);

		if (!stack.isEmpty()) {
			final int max = Math.min(s.getCount(), stack.getMaxStackSize() - stack.getCount());

			if (max > 0)
				if (s.getDamageValue() == stack.getDamageValue() && s.getItem() == stack.getItem() && ItemStack.tagMatches(s, stack) && target.canPlaceItem(slot, s)) {
					stack.grow(max);
					s.shrink(max);
					if (s.getCount() <= 0)
						s = ItemStack.EMPTY;
					if (stack.getCount() > stack.getMaxStackSize())
						stack.setCount(stack.getMaxStackSize());

					target.setItem(slot, stack.copy());

					if (!s.isEmpty())
						s = s.copy();
					return s;
				}
		} // stack is null (target)
		else if (target.canPlaceItem(slot, s)) {
			final ItemStack tmp = s.copy();
			if (!tmp.isEmpty()) {
				if (tmp.getCount() > tmp.getMaxStackSize())
					tmp.setCount(tmp.getMaxStackSize());
				s.shrink(tmp.getCount());
				if (s.getCount() <= 0)
					s = ItemStack.EMPTY;
			}

			target.setItem(slot, tmp.copy());
			// s.setItem(indx, null);

			return s;
		}
		return s;
	}

}
