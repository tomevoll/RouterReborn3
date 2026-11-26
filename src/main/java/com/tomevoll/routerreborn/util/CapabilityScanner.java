package com.tomevoll.routerreborn.util;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Flood-fills from a position through neighbouring block entities that expose a capability (or are "pass through"
 * blocks such as router conduits) and collects them.
 * <p>
 * The old class had an (unused, always disabled) background-thread mode with Thread.wait(); the scan now always runs
 * synchronously, {@code limitScanner} is ignored, {@link #isDone()} is always true and {@link #Tick()} does nothing.
 */
public class CapabilityScanner {

	Capability<?>			cap;
	public TileFilter		filter;
	private BlockPos		myPos;
	private List<InfoTile>	scanned	= new ArrayList<>();

	protected boolean CheckFilter(InfoTile tile, TileFilter filter) {
		if (filter.VisitNear) {
			tile.isPassthrew = filter.isPassThrew(tile.tile);
			return tile.isPassthrew || filter.isAllowed(tile);
		}
		return true; // we filter later if not visit near or we wont scan it all
	}

	public void clear() {
		this.scanned.clear();
	}

	private boolean contains(BlockEntity tile) {
		for (final InfoTile t : this.scanned)
			if (t.tile == tile)
				return true;
		return false;
	}

	/** Same visiting order as the old stream based version: add all new neighbours, then recurse into each. */
	private void scanFrom(Capability<?> cap, Level level, BlockPos position) {
		final List<InfoTile> found = new ArrayList<>();
		for (final Direction f : Direction.values()) {
			final BlockEntity t = level.getBlockEntity(position.relative(f));
			if (t == null || !(this.hasCapability(cap, t) || this.filter.isPassThrew(t)) || this.contains(t))
				continue;
			final InfoTile info = new InfoTile(t, level, t.getBlockPos(), this.filter.isPassThrew(t));
			if (this.CheckFilter(info, this.filter))
				found.add(info);
		}
		this.scanned.addAll(found);
		for (final InfoTile t : found)
			this.scanFrom(cap, level, t.tile.getBlockPos());
	}

	public List<InfoTile> getPassthrews() {
		this.removeMe(this.myPos);
		final List<InfoTile> retList = new ArrayList<>();
		for (final InfoTile infoTile : this.scanned)
			if (infoTile.isPassthrew)
				retList.add(infoTile);
		return retList;
	}

	public List<InfoTile> getObject() {
		this.removeMe(this.myPos);
		final List<InfoTile> retList = new ArrayList<>();
		for (final InfoTile infoTile : this.scanned)
			if (!infoTile.isPassthrew && this.filter.isAllowed(infoTile))
				retList.add(infoTile);
		return retList;
	}

	private boolean hasCapability(Capability<?> cap, @Nullable BlockEntity t) {
		if (t == null)
			return false;
		for (final Direction d : Direction.values())
			if (t.getCapability(cap, d).isPresent())
				return true;
		return false;
	}

	public boolean isDone() {
		return true;
	}

	private void removeMe(@Nullable BlockPos pos) {
		if (pos != null)
			this.scanned.removeIf(t -> t.pos.equals(pos));
	}

	/**
	 * Scan for all connected block entities with the capability.
	 *
	 * @param limitScanner ignored (see class doc)
	 * @param filter       filter to use, or null for none
	 */
	public void scanForCapability(Capability<?> cap, Level level, BlockPos position, int limitScanner, @Nullable TileFilter filter) {
		this.filter = filter == null ? new TileFilter() : filter;
		this.cap = cap;
		this.scanned = new ArrayList<>();
		this.myPos = position;
		this.scanFrom(cap, level, position);
	}

	/** Scan used by GUIs: returns the unfiltered list right away. */
	public List<InfoTile> scanForConnectedCapabilitySTA(Capability<?> cap, Level level, BlockPos position, List<Class<?>> passThrew) {
		this.filter = new TileFilter(new ArrayList<>(), passThrew, true);
		this.cap = cap;
		this.scanned = new ArrayList<>();
		this.myPos = position;
		this.scanFrom(cap, level, position);
		return this.getObject();
	}

	public void Tick() {
	}
}
