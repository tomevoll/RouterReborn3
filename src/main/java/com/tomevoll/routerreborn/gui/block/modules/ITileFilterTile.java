package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.util.InfoTile;

import java.util.List;

public interface ITileFilterTile {
	void doRescan();

	List<InfoTile> getUnfilteredList();
}
