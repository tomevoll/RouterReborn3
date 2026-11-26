package com.tomevoll.routerreborn.util;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Machine filter: list of block translation keys (white/blacklist) plus block entity classes to scan through. */
public class TileFilter {

	public boolean		BlackList	= false;
	public List<String>	filterList	= new ArrayList<>();
	private boolean		isDummy		= false;
	List<Class<?>>		passThrew;
	public boolean		VisitNear	= false;

	public TileFilter() {
		this.isDummy = true;
		this.passThrew = new ArrayList<>();
	}

	public TileFilter(List<String> tileNames, List<Class<?>> passThrew, boolean isBlackList) {
		this.filterList = tileNames;
		this.passThrew = passThrew;
		this.BlackList = isBlackList;
	}

	public TileFilter Copy() {
		final TileFilter t = new TileFilter(new ArrayList<>(), new ArrayList<>(), this.BlackList);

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
		return this.filterList.stream().anyMatch(t -> t.equalsIgnoreCase(tileName));
	}

	public boolean isPassThrew(BlockEntity tile) {
		if (this.isDummy)
			return false;
		return this.passThrew.stream().anyMatch(t -> t.isInstance(tile));
	}

	/** Reads the "machinefilter" child (replaces readFromNBT). */
	public void load(ValueInput in) {
		final ValueInput c = in.childOrEmpty("machinefilter");
		this.BlackList = c.getBooleanOr("blacklist", false);
		this.VisitNear = c.getBooleanOr("visitnear", false);
		this.filterList.clear();
		for (final ValueInput t : c.childrenListOrEmpty("filterlist"))
			this.filterList.add(t.getStringOr("value", ""));
	}

	/** Writes the "machinefilter" child (replaces writeToNBT). */
	public void save(ValueOutput out) {
		final ValueOutput c = out.child("machinefilter");
		c.putBoolean("blacklist", this.BlackList);
		c.putBoolean("visitnear", this.VisitNear);
		final ValueOutput.ValueOutputList list = c.childrenList("filterlist");
		for (final String element : this.filterList)
			list.addChild().putString("value", element);
	}
}
