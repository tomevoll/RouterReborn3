package com.tomevoll.routerreborn.util;

import com.tomevoll.routerreborn.tileentity.TileItemConduit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.SerializationTags;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.items.CapabilityItemHandler;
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
				return ItemStack.isSame(ret, stackToMatch);
			} else
				return false;
		} else
			for (int x = 0; x < handler.getSlots(); x++) {
				final ItemStack ret = handler.extractItem(x, 64, true);
				if (!ret.isEmpty())
					if (stackToMatch.isEmpty() || ItemStack.isSame(ret, stackToMatch)) {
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
				return ItemStack.isSame(ret, stackToMatch);
			} else
				return false;
		} else
			for (int x = 0; x < handler.getSlots(); x++) {
				final ItemStack ret = handler.extractItem(x, 64, true);
				if (!ret.isEmpty() && !out.insertToAny(ret, true).isEmpty())
					if (stackToMatch.isEmpty() || ItemStack.isSame(ret, stackToMatch)) {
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
				if (ItemStack.isSame(ret, target))
					return handler.extractItem(slot, limit, simulate);
				else
					return ItemStack.EMPTY;
			} else
				return ItemStack.EMPTY;
		} else
			for (int x = 0; x < handler.getSlots(); x++) {
				final ItemStack ret = handler.extractItem(x, limit, true);
				if (!ret.isEmpty())
					if (target.isEmpty() || ItemStack.isSame(ret, target)) {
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
				if (ItemStack.isSame(ret, target))
					return handler.extractItem(slot, limit, simulate);
				else
					return ItemStack.EMPTY;
			} else
				return ItemStack.EMPTY;
		} else
			for (int x = 0; x < handler.getSlots(); x++) {
				final ItemStack ret = handler.extractItem(x, limit, true);
				if (!ret.isEmpty() && !out.insertToAny(ret, true).isEmpty())
					if (target.isEmpty() || ItemStack.isSame(ret, target)) {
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
			final IItemHandler handler = tiles.get(i).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing).orElse(null);
			if (handler != null)
				// boolean canAccept = false;
				for (int x = 0; x < handler.getSlots(); x++)
					if (handler.insertItem(x, stack.copy(), true).getCount() < stack.getCount())
						// canAccept = true;
						return i;
		}

		// from 0 to startIndex
		for (int i = 0; i < startIndex; i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing).orElse(null);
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
			final IItemHandler handler = tiles.get(i).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side).orElse(null);
			if (handler != null)
				if (CanExtractFrom(handler, stack, slot, filter))
					return i;
		}
		for (int i = 0; i < startIndex; i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side).orElse(null);
			if (handler != null)
				if (CanExtractFrom(handler, stack, slot, filter))
					return i;
		}
		return -1;
	}

	public static int GetFirstHasAndCanAcceptStack(List<InfoTile> tiles, ItemStack stack, Direction facing) {
		for (int i = 0; i < tiles.size(); i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing).orElse(null);
			if (handler != null) {
				boolean canAccept = false;
				for (int x = 0; x < handler.getSlots(); x++) {
					if (handler.getItem(x).sameItem(stack) || (oredictMatch(stack, handler.getItem(0)) || oredictMatch(stack, handler.getItem(x)))) {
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
			final IItemHandler handler = tiles.get(i).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).orElse(null);
			if (handler != null) {
				final boolean canAccept = handler.insertItem(slot, stack.copy(), true).getCount() < stack.getCount();
				if (canAccept)
					return i;
			}
		}

		for (int i = 0; i < startIndex; i++) {
			final IItemHandler handler = tiles.get(i).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).orElse(null);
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
			final IItemHandler handler = tiles.get(i).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).orElse(null);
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
		final IItemHandler handler = tile.tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing).orElse(null);
		if (handler != null) {
			boolean	canAccept	= false;
			boolean	hasItem		= false;
			for (int x = 0; x < handler.getSlots(); x++) {
				if (handler.getItem(x).sameItem(stack) || (oredictMatch(stack, handler.getItem(0)) || oredictMatch(stack, handler.getItem(x)))) {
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

	public static boolean oredictMatch(ItemStack stack1, ItemStack stack2) {

		final Collection<ResourceLocation>	list	= SerializationTags.getInstance().getItems().getMatchingTags(stack1.getItem());
		final Set<ResourceLocation>			tags	= stack2.getItem().getTags();

		if (list != null && list.size() > 0 && tags != null && tags.size() > 0)
			for (final ResourceLocation res : tags)
				if (res.getNamespace().equalsIgnoreCase("forge"))
					if ((res.getPath().startsWith("ores/") || res.getPath().startsWith("ingots/") || res.getPath().startsWith("dusts/")))
						if (list.contains(res))
							return true;
		return false;
	}

	public static boolean SlotHasTypeAndCanAcceptStack(InfoTile tile, Direction facing, ItemStack stack, int slot) {
		final IItemHandler handler = tile.tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing).orElse(null);
		if (handler != null) {
			return handler.insertItem(slot, stack.copy(), true).getCount() < stack.getCount();

			// if (!canAccept)
			// return false;

			/*
			 * for (int x = 0; x < handler.getSlots(); x++) { if (handler.getItem(x).sameItem(stack) || oredictMatch(stack, handler.getItem(x))) { return true; } }
			 */
		}
		return false;
	}

}
