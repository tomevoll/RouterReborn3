package com.tomevoll.routerreborn.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;

public class TileFilter {

	public boolean		BlackList	= false;
	public List<String>	filterList	= new ArrayList<String>();
	private boolean		isDummy		= false;
	List<Class<?>>		passThrew;
	public boolean		VisitNear	= false;

	public TileFilter() {
		this.isDummy = true;
	}

	public TileFilter(List<String> tileNames, List<Class<?>> passThrew, boolean isBlackList) {
		this.filterList = tileNames;
		this.passThrew = passThrew;
		this.BlackList = isBlackList;
	}

	public TileFilter Copy() {
		final TileFilter t = new TileFilter(new ArrayList<String>(), new ArrayList<Class<?>>(), this.BlackList);

		t.filterList.addAll(this.filterList);
		t.passThrew.addAll(this.passThrew);
		t.BlackList = this.BlackList;
		t.VisitNear = this.VisitNear;

		t.isDummy = this.isDummy;
		return t;
	}

	public boolean isAllowed(InfoTile tile) {
		if (this.isDummy)
			return true;

		if (this.BlackList)
			return !this.isInFilter(tile.invName);
		else
			return this.isInFilter(tile.invName);
	}

	private boolean isInFilter(String tileName) {
		return this.filterList.stream().filter(t -> t.equalsIgnoreCase(tileName)).findAny().isPresent();
	}

	public boolean isPassThrew(BlockEntity tile) {
		if (this.isDummy)
			return false;
		return this.passThrew.stream().filter(t -> t.isInstance(tile)).findAny().isPresent();
	}

	public void readFromNBT(CompoundTag tag) {
		final CompoundTag c = tag.getCompound("machinefilter");
		this.BlackList = c.getBoolean("blacklist");
		this.VisitNear = c.getBoolean("visitnear");
		this.filterList.clear();
		final ListTag list = c.getList("filterlist", 10);
		for (int i = 0; i < list.size(); i++) {
			final CompoundTag t = list.getCompound(i);
			this.filterList.add(t.getString("value"));

		}
	}

	public CompoundTag save(CompoundTag tag) {
		final CompoundTag c = new CompoundTag();
		c.putBoolean("blacklist", this.BlackList);
		c.putBoolean("visitnear", this.VisitNear);

		final ListTag list = new ListTag();
		for (final String element : this.filterList) {
			final CompoundTag t = new CompoundTag();
			t.putString("value", element);

			list.add(t);
		}

		c.put("filterlist", list);
		tag.put("machinefilter", c);

		return tag;
	}

}
