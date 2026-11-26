package com.tomevoll.routerreborn.util;

import com.tomevoll.routerreborn.tileentity.TileItemConduit;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

public class TransferHelper {

	public static boolean CanExtractFrom(IItemHandler handler, ItemStack stackToMatch, int slot, ItemFilter filter) {

		if (!stackToMatch.isEmpty() && stackToMatch.getCount() >= stackToMatch.getMaxStackSize())
			return false;

		if (slot > -1) {
			if (slot >= handler.getSlots())
				return false;
			final ItemStack ret = handler.extractItem(slot, 64, true);
			if (!ret.isEmpty()) {
				if (filter != null && !filter.checkFilter(ret))
					return false;
				if (stackToMatch.isEmpty())
					return true;
				return ItemStack.isSameItem(ret, stackToMatch);
			} else
				return false;
		} else
			for (int x = 0; x < handler.getSlots(); x++) {
				final ItemStack ret = handler.extractItem(x, 64, true);
				if (!ret.isEmpty())
					if (stackToMatch.isEmpty() || ItemStack.isSameItem(ret, stackToMatch)) {
						if (filter == null || filter.checkFilter(ret))
							return true;
					}
			}
		return false;
	}

	public static boolean CanExtractFrom(IItemHandler handler, ItemStack stackToMatch, int slot, ItemFilter filter, TileItemConduit out) {

		// if (!stackToMatch.isEmpty() && stackToMatch.getCount() > stackToMatch.getMaxStackSize())
		// return false;
		if (!stackToMatch.isEmpty() && out != null && out.insertToAny(stackToMatch, true).isEmpty())
			return false;

		if (slot > -1) {
			if (slot >= handler.getSlots())
				return false;
			final ItemStack ret = handler.extractItem(slot, 64, true);
			if (!ret.isEmpty() && !out.insertToAny(stackToMatch, true).isEmpty()) {
				if (filter != null && !filter.checkFilter(ret))
					return false;
				if (stackToMatch.isEmpty())
					return true;
				return ItemStack.isSameItem(ret, stackToMatch);
			} else
				return false;
		} else
			for (int x = 0; x < handler.getSlots(); x++) {
				final ItemStack ret = handler.extractItem(x, 64, true);
				if (!ret.isEmpty() && !out.insertToAny(ret, true).isEmpty())
					if (stackToMatch.isEmpty() || ItemStack.isSameItem(ret, stackToMatch)) {
						if (filter == null || filter.checkFilter(ret))
							return true;
					}
			}
		return false;
	}

	public static ItemStack ExtractFrom(IItemHandler handler, ItemStack target, int slot, ItemFilter filter, int maxExtract, boolean simulate) {

		if (handler == null)
			return ItemStack.EMPTY;
		int limit = target.isEmpty() ? 64 : target.getMaxStackSize() - target.getCount();

		limit = Math.min(limit, maxExtract);

		if (limit <= 0)
			return ItemStack.EMPTY;

		if (!target.isEmpty() && filter != null && !filter.checkFilter(target))
			return ItemStack.EMPTY;

		if (!target.isEmpty() && target.getCount() >= target.getMaxStackSize())
			return ItemStack.EMPTY;

		if (slot > -1) {
			if (slot >= handler.getSlots())
				return ItemStack.EMPTY;
			final ItemStack ret = handler.extractItem(slot, 64, true);
			if (!ret.isEmpty()) {
				if (filter != null && !filter.checkFilter(ret))
					return ItemStack.EMPTY;
				if (target.isEmpty())
					return handler.extractItem(slot, limit, simulate);
				if (ItemStack.isSameItem(ret, target))
					return handler.extractItem(slot, limit, simulate);
				else
					return ItemStack.EMPTY;
			} else
				return ItemStack.EMPTY;
		} else
			for (int x = 0; x < handler.getSlots(); x++) {
				final ItemStack ret = handler.extractItem(x, limit, true);
				if (!ret.isEmpty())
					if (target.isEmpty() || ItemStack.isSameItem(ret, target)) {
						if (filter == null || filter.checkFilter(ret))
							return handler.extractItem(x, limit, simulate);
					}
			}
		return ItemStack.EMPTY;
	}

	public static ItemStack ExtractFrom(IItemHandler handler, ItemStack target, int slot, ItemFilter filter, int maxExtract, boolean simulate, TileItemConduit out) {

		int limit = target.isEmpty() ? 64 : target.getMaxStackSize();

		limit = Math.min(limit, maxExtract);

		if (limit <= 0)
			return ItemStack.EMPTY;

		if (!target.isEmpty() && filter != null && !filter.checkFilter(target))
			return ItemStack.EMPTY;

		if (!target.isEmpty() && target.getCount() >= target.getMaxStackSize())
			target.setCount(target.getMaxStackSize());

		if (!target.isEmpty() && out != null && out.insertToAny(target, true).isEmpty())
			return ItemStack.EMPTY;

		if (slot > -1) {
			if (slot >= handler.getSlots())
				return ItemStack.EMPTY;
			final ItemStack ret = handler.extractItem(slot, 64, true);
			if (!ret.isEmpty() && !out.insertToAny(ret, true).isEmpty()) {
				if (filter != null && !filter.checkFilter(ret))
					return ItemStack.EMPTY;
				if (target.isEmpty())
					return handler.extractItem(slot, limit, simulate);
				if (ItemStack.isSameItem(ret, target))
					return handler.extractItem(slot, limit, simulate);
				else
					return ItemStack.EMPTY;
			} else
				return ItemStack.EMPTY;
		} else
			for (int x = 0; x < handler.getSlots(); x++) {
				final ItemStack ret = handler.extractItem(x, limit, true);
				if (!ret.isEmpty() && !out.insertToAny(ret, true).isEmpty())
					if (target.isEmpty() || ItemStack.isSameItem(ret, target)) {
						if (filter == null || filter.checkFilter(ret))
							return handler.extractItem(x, limit, simulate);
					}
			}
		return ItemStack.EMPTY;
	}

	public static List<ItemStack> getContentOfInventory(IItemHandler handler) {
		final List<ItemStack> lst = new ArrayList<ItemStack>();
		for (int i = 0; i < handler.getSlots(); i++) {
			final ItemStack inv = handler.extractItem(i, 64, true);
			if (!inv.isEmpty())
				lst.add(inv);

		}

		return lst;
	}

	public static int GetFirstCanAcceptStack(List<InfoTile> tiles, ItemStack stack, Direction facing, int startIndex) {

		// Go from start index to end
		for (int i = startIndex; i < tiles.size(); i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(ForgeCapabilities.ITEM_HANDLER, facing).orElse(null);
			if (handler != null)
				// boolean canAccept = false;
				for (int x = 0; x < handler.getSlots(); x++)
					if (handler.insertItem(x, stack.copy(), true).getCount() < stack.getCount())
						// canAccept = true;
						return i;
		}

		// from 0 to startIndex
		for (int i = 0; i < startIndex; i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(ForgeCapabilities.ITEM_HANDLER, facing).orElse(null);
			if (handler != null)
				// boolean canAccept = false;
				for (int x = 0; x < handler.getSlots(); x++)
					if (handler.insertItem(x, stack.copy(), true).getCount() < stack.getCount())
						// canAccept = true;
						return i;
		}
		return -1;
	}

	public static int GetFirstCanExtractFrom(List<InfoTile> tiles, ItemStack stack, int slot, Direction side, ItemFilter filter, int startIndex) {
		for (int i = startIndex; i < tiles.size(); i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
			if (handler != null)
				if (CanExtractFrom(handler, stack, slot, filter))
					return i;
		}
		for (int i = 0; i < startIndex; i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
			if (handler != null)
				if (CanExtractFrom(handler, stack, slot, filter))
					return i;
		}
		return -1;
	}

	public static int GetFirstHasAndCanAcceptStack(List<InfoTile> tiles, ItemStack stack, Direction facing) {
		for (int i = 0; i < tiles.size(); i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(ForgeCapabilities.ITEM_HANDLER, facing).orElse(null);
			if (handler != null) {
				boolean canAccept = false;
				for (int x = 0; x < handler.getSlots(); x++) {
					if (ItemStack.isSameItem(handler.getStackInSlot(x), stack) || (oredictMatch(stack, handler.getStackInSlot(0)) || oredictMatch(stack, handler.getStackInSlot(x)))) {
						if (handler.insertItem(x, stack.copy(), true).getCount() < stack.getCount())
							return i;
						if (canAccept)
							return i;
					}
					if (handler.insertItem(x, stack.copy(), true).getCount() < stack.getCount()) {
						canAccept = true;
						// if (hasItem)
						return i;
					}

				}

			}
		}
		return -1;
	}

	public static int GetFirstSlotCanAcceptStack(List<InfoTile> tiles, ItemStack stack, int slot, int startIndex) {
		// from startIndex to end
		for (int i = startIndex; i < tiles.size(); i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
			if (handler != null) {
				final boolean canAccept = handler.insertItem(slot, stack.copy(), true).getCount() < stack.getCount();
				if (canAccept)
					return i;
			}
		}

		for (int i = 0; i < startIndex; i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
			if (handler != null) {
				final boolean canAccept = handler.insertItem(slot, stack.copy(), true).getCount() < stack.getCount();
				if (canAccept)
					return i;
			}
		}
		return -1;
	}

	public static int GetFirstSlotHasAndCanAcceptStack(List<InfoTile> tiles, ItemStack stack, int slot) {
		for (int i = 0; i < tiles.size(); i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
			if (handler != null) {
				final boolean canAccept = handler.insertItem(slot, stack.copy(), true).getCount() < stack.getCount();
				// boolean hasItem = false;

				if (canAccept)
					return i;

			}
		}
		return -1;
	}

	public static boolean HasTypeAndCanAcceptStack(InfoTile tile, Direction facing, ItemStack stack) {
		final IItemHandler handler = tile.tile.getCapability(ForgeCapabilities.ITEM_HANDLER, facing).orElse(null);
		if (handler != null) {
			boolean	canAccept	= false;
			boolean	hasItem		= false;
			for (int x = 0; x < handler.getSlots(); x++) {
				if (ItemStack.isSameItem(handler.getStackInSlot(x), stack) || (oredictMatch(stack, handler.getStackInSlot(0)) || oredictMatch(stack, handler.getStackInSlot(x)))) {
					if (handler.insertItem(x, stack.copy(), true).getCount() < stack.getCount())
						return true;
					hasItem = true;
					if (canAccept)
						return true;
				}
				if (handler.insertItem(x, stack.copy(), true).getCount() < stack.getCount()) {
					canAccept = true;
					if (hasItem)
						return true;
				}

			}

		}
		return false;
	}

	public static ItemStack insertStackToAny(IItemHandler handler, ItemStack stack, int maxCount, boolean simulate) {
		int			count		= maxCount;
		ItemStack	toTransfer	= stack.copy();
		toTransfer.setCount(Math.min(count, stack.getCount()));
		count = toTransfer.getCount();

		for (int i = 0; i < handler.getSlots(); i++) {

			toTransfer = handler.insertItem(i, toTransfer.copy(), simulate);
			if (toTransfer.isEmpty())
				break;
		}

		count = count - toTransfer.getCount();
		toTransfer = stack.copy();
		toTransfer.setCount(stack.getCount() - count);
		if (toTransfer.getCount() <= 0)
			return ItemStack.EMPTY;
		else
			return toTransfer.copy();

	}

	public static ItemStack insertStackToSlot(IItemHandler handler, ItemStack stack, int maxCount, int slot) {
		int			count		= maxCount;
		ItemStack	toTransfer	= stack.copy();
		toTransfer.setCount(Math.min(count, stack.getCount()));
		count = toTransfer.getCount();

		toTransfer = handler.insertItem(slot, toTransfer, false);

		count = count - toTransfer.getCount();
		toTransfer = stack.copy();
		toTransfer.setCount(stack.getCount() - count);
		if (toTransfer.getCount() <= 0)
			return ItemStack.EMPTY;
		else
			return toTransfer.copy();

	}

	/**
	 * True if both stacks share an ore/ingot/dust tag. 1.16 used "forge:ores/..." tags; 26.x uses the common "c:" tags,
	 * both namespaces are accepted.
	 */
	public static boolean oredictMatch(ItemStack stack1, ItemStack stack2) {
		if (stack1.isEmpty() || stack2.isEmpty())
			return false;
		final Set<TagKey<Item>> list = stack1.typeHolder().tags().collect(Collectors.toSet());
		if (list.isEmpty())
			return false;
		return stack2.typeHolder().tags().anyMatch(tag -> {
			final Identifier res = tag.location();
			final String ns = res.getNamespace();
			final String path = res.getPath();
			return (ns.equals("forge") || ns.equals("c")) && (path.startsWith("ores/") || path.startsWith("ingots/") || path.startsWith("dusts/")) && list.contains(tag);
		});
	}

	public static boolean SlotHasTypeAndCanAcceptStack(InfoTile tile, Direction facing, ItemStack stack, int slot) {
		final IItemHandler handler = tile.tile.getCapability(ForgeCapabilities.ITEM_HANDLER, facing).orElse(null);
		if (handler != null) {
			return handler.insertItem(slot, stack.copy(), true).getCount() < stack.getCount();

			// if (!canAccept)
			// return false;

			/*
			 * for (int x = 0; x < handler.getSlots(); x++) { if (ItemStack.isSameItem(handler.getStackInSlot(x), stack) || oredictMatch(stack, handler.getStackInSlot(x))) { return true; } }
			 */
		}
		return false;
	}

}
