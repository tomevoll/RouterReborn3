package com.tomevoll.routerreborn.util;

import com.tomevoll.routerreborn.tileentity.TileConduit;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractConduitConnector;

import java.util.List;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;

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
				if (this.useOreDict)
					return TransferHelper.oredictMatch(it, item);
				if (it.getItem() == item.getItem())
					if (!this.useMeta)
						return this.whiteList;
					else if (it.getDamageValue() == item.getDamageValue())
						if (it.getTag() == item.getTag())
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

			if (slot.sameItem(item) || (this.useOreDict && TransferHelper.oredictMatch(item, slot))) {
				int count = 0;
				for (final ItemStack stack : itemsOrg)
					if (stack.sameItem(slot) || (this.useOreDict && TransferHelper.oredictMatch(stack, slot)))
						count += stack.getCount();

				if (slot.getCount() > count)
					return slot.getCount() - count;
				else
					return 0;
			}

		}
		return 0;
	}

	public void dropContents(BlockEntity conduit) {
		final int	x			= conduit.getBlockPos().getX();
		final int	y			= conduit.getBlockPos().getY();
		final int	z			= conduit.getBlockPos().getZ();

		boolean		isChanged	= false;
		for (int i = 0; i < this.slots.length; i++)
			if (!this.slots[i].isEmpty()) {
				Containers.dropItemStack(conduit.getLevel(), x, y, z, this.slots[i]);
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
	public void readFromNBT(CompoundTag tagCompound) {
		super.readFromNBT(tagCompound);
		final ListTag tagList = tagCompound.getList("itemfilter", 10);
		for (int i = 0; i < tagList.size(); i++) {
			final CompoundTag	tag		= tagList.getCompound(i);
			final byte			slot	= tag.getByte("Slot");

			this.slots[slot] = ItemStack.read(tag);
		}

		this.useOreDict = tagCompound.getBoolean("useOreDict");
		this.whiteList = tagCompound.getBoolean("whiteList");
		this.useMeta = tagCompound.getBoolean("useMeta");
		this.isKeepStock = tagCompound.getBoolean("keepStock");

	}

	@Override
	public void setConnectionType(TileConduit conduit, int type) {
		if ((type == 0 || type == 1) && this.getConnectionType(true) > 1)
			this.dropContents(conduit);

		if (type != TileConduit.CONNECTOR_INPUT)
			if (this.dropUpgrades(conduit))
				conduit.setChanged();

		super.setConnectionType(conduit, type);
	}

	@Override
	public void setForced(TileConduit conduit, boolean forced) {
		if (this.getConnectionType(true) > 1 && !this.getForced())
			this.dropContents(conduit);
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

	@Override
	public CompoundTag save(CompoundTag tag) {
		tag = super.save(tag);
		final ListTag list = new ListTag();
		for (int i = 0; i < this.slots.length; i++) {
			final CompoundTag	t		= new CompoundTag();
			final ItemStack		stack	= this.slots[i];

			t.putByte("Slot", (byte) i);
			stack.write(t);
			list.add(t);
		}

		tag.put("itemfilter", list);

		tag.putBoolean("useOreDict", this.useOreDict);
		tag.putBoolean("whiteList", this.whiteList);
		tag.putBoolean("useMeta", this.useMeta);
		tag.putBoolean("keepStock", this.isKeepStock);
		return tag;
	}

}
