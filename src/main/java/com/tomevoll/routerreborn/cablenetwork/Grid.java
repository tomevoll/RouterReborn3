package com.tomevoll.routerreborn.cablenetwork;

import com.tomevoll.routerreborn.tileentity.TileConduit;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Grid {
	public final UUID uuid;
	public List<TileConduit>	cable	= new ArrayList<TileConduit>();
	public List<TileConduit>	input	= new ArrayList<TileConduit>();
	public List<TileConduit>	output	= new ArrayList<TileConduit>();

	public Grid(UUID uuid) {
		this.uuid = uuid;
	}

	public boolean containsCable(TileConduit tileConduit) {
		for (final TileConduit tile : this.cable)
			if (tile.getBlockPos().equals(tileConduit.getBlockPos()))
				return true;
		return false;
	}

	public boolean containsInput(TileConduit tileConduit) {
		for (final TileConduit tile : this.input)
			if (tile.getBlockPos().equals(tileConduit.getBlockPos()))
				return true;
		return false;
	}

	public boolean containsOutput(TileConduit tileConduit) {
		for (final TileConduit tile : this.output)
			if (tile.getBlockPos().equals(tileConduit.getBlockPos()))
				return true;
		return false;
	}

	public void findAndRemoveAll(TileConduit tile) {
		this.findAndRemoveInput(tile);
	}

	public void findAndRemoveCable(TileConduit tile) {
		final List<TileConduit> lst = new ArrayList<TileConduit>();
		for (final TileConduit t : this.cable)
			if (tile.getBlockPos().equals(t.getBlockPos()))
				lst.add(t);

		for (final TileConduit t : lst)
			this.cable.remove(t);

		lst.clear();
	}

	public void findAndRemoveInput(TileConduit tile) {
		final List<TileConduit> lst = new ArrayList<TileConduit>();
		for (final TileConduit t : this.input)
			if (tile.getBlockPos().equals(t.getBlockPos()))
				lst.add(t);

		for (final TileConduit t : lst)
			this.input.remove(t);

		lst.clear();
	}

	public void findAndRemoveOutput(TileConduit tile) {
		final List<TileConduit> lst = new ArrayList<TileConduit>();
		for (final TileConduit t : this.output)
			if (tile.getBlockPos().equals(t.getBlockPos()))
				lst.add(t);

		for (final TileConduit t : lst)
			this.output.remove(t);

		lst.clear();
	}

	public int getDimensions() {
		return this.output.size() + this.input.size() + this.cable.size();
	}

}
