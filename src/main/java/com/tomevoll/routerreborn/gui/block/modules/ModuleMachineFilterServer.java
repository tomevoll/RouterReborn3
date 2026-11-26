package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;
import com.tomevoll.routerreborn.util.InfoTile;
import com.tomevoll.routerreborn.util.TileFilter;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;

public class ModuleMachineFilterServer extends GuiModuleComon {
	TileFilter		_filter;
	TileFilter		filter;
	ITileFilterTile	tile;

	Set<String>		unfiltered;

	public ModuleMachineFilterServer(ITileFilterTile tile, TileFilter filter, Direction side) {
		super(side);
		this.tile = tile;
		this.filter = filter;

	}

	@Override
	public void broadcastChanges(Inventory playerInv, AbstractGuiTile t) {
		super.broadcastChanges(playerInv, t);

		if (this.unfiltered == null) {
			this.unfiltered = new HashSet<String>();

			for (final InfoTile ti : this.tile.getUnfilteredList())
				this.unfiltered.add(ti.invName);

			String fullList = "";
			for (final String un : this.unfiltered)
				fullList += un + ":";

			this.sendToClient(1, 0, fullList);

		}

		if (!this.isFilterEqual(this.filter, this._filter)) {
			String fullList = "";
			fullList = "";
			for (final String fil : this.filter.filterList)
				fullList += fil + ":";

//		System.out.println("Change detected in TileFilter");
			this.sendToClient(2, 0, fullList);

			this.sendToClient(4, this.filter.BlackList ? 1 : 0);
			this.sendToClient(3, this.filter.VisitNear ? 1 : 0);

			this._filter = this.filter.Copy();
		}

	}

	@Override
	public String getModuleID() {
		return "machinefilter";
	}

	private boolean isFilterEqual(TileFilter fil, TileFilter _fil) {

		if (_fil == null)
			return false;

		if (fil.BlackList != _fil.BlackList)
			return false;
		if (fil.VisitNear != _fil.VisitNear)
			return false;
		if (fil.filterList != null && _fil.filterList != null) {
			if (fil.filterList.size() != _fil.filterList.size())
				return false;
			for (int i = 0; i < fil.filterList.size(); i++)
				if (!fil.filterList.get(i).equalsIgnoreCase(_fil.filterList.get(i)))
					return false;
		} else {
			if (fil.filterList == null && _fil.filterList != null)
				return false;
			return _fil.filterList != null || fil.filterList == null;

		}

		return true;
	}

	@Override
	public void onNetworkMessage(int cmd, int val2, String val1) {
		super.onNetworkMessage(cmd, val2, val1);
		if (cmd == 1) {
			this.filter.filterList.clear();
			final String[] l = val1.split(":");
			for (final String rName : l)
				if (!rName.equalsIgnoreCase(""))
					this.filter.filterList.add(rName);
			this.tile.doRescan();
		}
		if (cmd == 2) {

			this.filter.BlackList = val2 == 1;
			this.tile.doRescan();
		}
		if (cmd == 3) {
			this.filter.VisitNear = val2 == 1;
			this.tile.doRescan();
		}

		((BlockEntity) this.tile).setChanged();
	}

	@Override
	public void register(AbstractGuiTile tile, GuiContainerBase container, Inventory inv) {
	}

}
