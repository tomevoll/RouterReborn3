package com.tomevoll.routerreborn.util;

import java.util.List;

import com.tomevoll.routerreborn.tileentity.TileConduit;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractConduitConnector;

import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Item conduit side / router item filter: 9 ghost slots plus whitelist/meta/tag/keep-stock options. */
public class ItemFilter extends AbstractConduitConnector {

	private boolean				isKeepStock	= false;

	private final ItemStack[]	slots		= new ItemStack[9];
	private boolean				useMeta		= true;
	private boolean				useOreDict	= true;
	private boolean				whiteList	= true;

	public ItemFilter() {
		this(false, false, true);
	}

	public ItemFilter(boolean useOreDict, boolean useMeta, boolean whiteList) {
		this.setUseOreDict(useOreDict);
		this.setUseMeta(useMeta);
		this.setWhiteList(whiteList);

		if (this.getUseOreDict())
			this.setUseMeta(false);

		for (int i = 0; i < 9; i++)
			this.slots[i] = ItemStack.EMPTY;
	}

	@Override
	public boolean checkFilter(ItemStack item) {
		if (item.isEmpty())
			return false;

		for (int i = 0; i < 9; i++) {
			final ItemStack it = this.slots[i];
			if (!it.isEmpty()) {
				// tag ("ore dictionary") matching: check every filter slot, not just the first one (old bug)
				if (this.useOreDict) {
					if (TransferHelper.oredictMatch(it, item))
						return this.whiteList;
					continue;
				}
				if (it.getItem() == item.getItem())
					if (!this.useMeta)
						return this.whiteList;
					// "use meta": damage and components must match (old code compared damage + NBT)
					else if (ItemStack.isSameItemSameComponents(it, item))
						return this.whiteList;
			}
		}
		return !this.whiteList;
	}

	@Override
	public int checkKeepStock(ItemStack item, List<ItemStack> itemsOrg) {
		if (item.isEmpty())
			return 0;

		for (int i = 0; i < 9; i++) {
			final ItemStack slot = this.slots[i];

			if ((!slot.isEmpty() && ItemStack.isSameItem(slot, item)) || (this.useOreDict && TransferHelper.oredictMatch(item, slot))) {
				int count = 0;
				for (final ItemStack stack : itemsOrg)
					if (ItemStack.isSameItem(stack, slot) || (this.useOreDict && TransferHelper.oredictMatch(stack, slot)))
						count += stack.getCount();

				if (slot.getCount() > count)
					return slot.getCount() - count;
				else
					return 0;
			}
		}
		return 0;
	}

	/** Drops the filter's ghost items at the block entity (they are real items in this mod). */
	public void dropItems(BlockEntity conduit) {
		boolean isChanged = false;
		for (int i = 0; i < this.slots.length; i++)
			if (!this.slots[i].isEmpty()) {
				drop(conduit, this.slots[i]);
				this.slots[i] = ItemStack.EMPTY;
				isChanged = true;
			}

		if (isChanged)
			conduit.setChanged();
	}

	@Override
	public boolean getKeepStock() {
		if (this.getConnectionType(false) == TileConduit.CONNECTOR_INPUT)
			this.isKeepStock = false;
		return this.isKeepStock;
	}

	@Override
	public ItemStack getSlot(int index) {
		return this.slots[index];
	}

	@Override
	public int getSlotCount() {
		return this.slots.length;
	}

	@Override
	public boolean getUseMeta() {
		return this.useMeta;
	}

	@Override
	public boolean getUseOreDict() {
		return this.useOreDict;
	}

	@Override
	public boolean getWhiteList() {
		return this.whiteList;
	}

	@Override
	public void load(ValueInput in) {
		super.load(in);
		for (int i = 0; i < this.slots.length; i++)
			this.slots[i] = ItemStack.EMPTY;
		for (final ItemStackWithSlot s : in.listOrEmpty("itemfilter", ItemStackWithSlot.CODEC))
			if (s.isValidInContainer(this.slots.length))
				this.slots[s.slot()] = s.stack();

		this.useOreDict = in.getBooleanOr("useOreDict", false);
		this.whiteList = in.getBooleanOr("whiteList", false);
		this.useMeta = in.getBooleanOr("useMeta", false);
		this.isKeepStock = in.getBooleanOr("keepStock", false);
	}

	@Override
	public void save(ValueOutput out) {
		super.save(out);
		final ValueOutput.TypedOutputList<ItemStackWithSlot> list = out.list("itemfilter", ItemStackWithSlot.CODEC);
		for (int i = 0; i < this.slots.length; i++)
			if (!this.slots[i].isEmpty())
				list.add(new ItemStackWithSlot(i, this.slots[i]));

		out.putBoolean("useOreDict", this.useOreDict);
		out.putBoolean("whiteList", this.whiteList);
		out.putBoolean("useMeta", this.useMeta);
		out.putBoolean("keepStock", this.isKeepStock);
	}

	@Override
	public void setConnectionType(TileConduit conduit, int type) {
		if ((type == 0 || type == 1) && this.getConnectionType(true) > 1)
			this.dropItems(conduit);

		if (type != TileConduit.CONNECTOR_INPUT)
			if (this.dropUpgrades(conduit))
				conduit.setChanged();

		super.setConnectionType(conduit, type);
	}

	@Override
	public void setForced(TileConduit conduit, boolean forced) {
		if (this.getConnectionType(true) > 1 && !this.getForced())
			this.dropItems(conduit);
		if (this.getConnectionType(true) != TileConduit.CONNECTOR_INPUT || !this.getForced())
			if (this.dropUpgrades(conduit))
				conduit.setChanged();

		super.setForced(conduit, forced);
	}

	@Override
	public void setKeepStock(boolean isKeepStock) {
		if (this.getConnectionType(false) == TileConduit.CONNECTOR_INPUT)
			this.isKeepStock = false;
		else
			this.isKeepStock = isKeepStock;
	}

	@Override
	public void setSlot(int slot, ItemStack stack) {
		this.slots[slot] = stack;
	}

	@Override
	public void setUseMeta(boolean useMeta) {
		this.useMeta = useMeta;
		if (this.useMeta)
			this.useOreDict = false;
	}

	@Override
	public void setUseOreDict(boolean useOreDict) {
		this.useOreDict = useOreDict;
		if (this.useOreDict) {
			this.setUseMeta(false);
			this.whiteList = true;
		}
	}

	@Override
	public void setWhiteList(boolean whiteList) {
		this.whiteList = whiteList;
	}
}
