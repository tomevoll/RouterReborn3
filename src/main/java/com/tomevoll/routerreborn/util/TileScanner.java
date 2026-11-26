package com.tomevoll.routerreborn.util;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Flood-fills from a position through neighbouring block entities of the given classes (or "pass through" classes
 * from the filter) and collects them.
 * <p>
 * The old (always disabled) background-thread mode is gone: scans run synchronously, {@code limitScanner} is ignored,
 * {@link #isDone()} is always true and {@link #Tick()} does nothing.
 */
public class TileScanner {

	public TileFilter		filter;
	private BlockPos		myPos;
	private List<InfoTile>	scanned	= new ArrayList<>();
	List<Class<?>>			types;

	private boolean contains(BlockEntity tile) {
		for (final InfoTile t : this.scanned)
			if (t.tile == tile)
				return true;
		return false;
	}

	private void scanFrom(List<Class<?>> types, Level level, BlockPos position, TileFilter filter) {
		final List<InfoTile> found = new ArrayList<>();
		for (final Direction f : Direction.values()) {
			final BlockEntity t = level.getBlockEntity(position.relative(f));
			if (t == null || !(this.isInstanceOf(types, t) || filter.isPassThrew(t)) || this.contains(t))
				continue;
			found.add(new InfoTile(t, level, t.getBlockPos(), filter.isPassThrew(t)));
		}
		this.scanned.addAll(found);
		for (final InfoTile t : found)
			this.scanFrom(types, level, t.tile.getBlockPos(), filter);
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

	public boolean isDone() {
		return true;
	}

	private boolean isInstanceOf(List<Class<?>> classes, BlockEntity tile) {
		for (final Class<?> c : classes)
			if (c.isInstance(tile))
				return true;
		return false;
	}

	private void removeMe(@Nullable BlockPos pos) {
		if (pos != null)
			this.scanned.removeIf(t -> t.pos.equals(pos));
	}

	/**
	 * Scan for all connected block entities of the given types (and the filter's pass-through classes).
	 *
	 * @param limitScanner ignored (see class doc)
	 * @param filter       filter to use, or null for none
	 */
	public void scanForConnectedTiles(List<Class<?>> types, Level level, BlockPos position, int limitScanner, @Nullable TileFilter filter) {
		this.filter = filter == null ? new TileFilter() : filter;
		this.types = types;
		this.scanned = new ArrayList<>();
		this.myPos = position;
		this.scanFrom(types, level, position, this.filter);
	}

	/** Scan used by GUIs: returns the list right away. */
	public List<InfoTile> scanForConnectedTilesSTA(List<Class<?>> types, Level level, BlockPos position) {
		this.filter = new TileFilter();
		this.types = types;
		this.scanned = new ArrayList<>();
		this.myPos = position;
		this.scanFrom(types, level, position, this.filter);
		return this.getObject();
	}

	public void Tick() {
	}
}
