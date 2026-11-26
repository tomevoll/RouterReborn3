package com.tomevoll.routerreborn.util;

import static java.util.stream.Collectors.toList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;

public class CapabilityScanner {

	Capability<?>					cap;
	private final List<Direction>	face			= Arrays.asList(Direction.values());
	public TileFilter				filter;
	private int						limitscan		= 0;
	// private boolean shedulenewRun = false;
	private BlockPos				myPos;
	private List<InfoTile>			scanned;
	private int						scannedCount	= 0;

	protected boolean CheckFilter(InfoTile tile, TileFilter filter) {
		if (filter.VisitNear) {
			tile.isPassthrew = filter.isPassThrew(tile.tile);
			return tile.isPassthrew || filter.isAllowed(tile);
		} else
			return true; // we filter later if not visit near or we wont scan it all
	}

	public void clear() {
		this.scanned.clear();

	}

	private boolean Contains(List<InfoTile> scanned2, BlockEntity tile) {
		return this.scanned.stream().filter(t -> t.tile == tile).findAny().isPresent();

	}

	private List<InfoTile> getAllConnectedWithCapability(Capability<?> cap2, Level world, BlockPos position, TileFilter filter2) {

		final List<InfoTile> mSet = this.face.stream().optionallyFormat(f -> this.getTile(position, world, f.getNormal())).filter(t -> t != null).filter(t -> this.hasCapability(cap2, t) || this.filter.isPassThrew(t)).filter(t -> !this
				.Contains(this.scanned, t)).optionallyFormat(t -> new InfoTile(t, world, t.getBlockPos(), this.filter.isPassThrew(t))).filter(t -> this.CheckFilter(t, this.filter)).collect(toList());

		this.scanned.addAll(mSet);

		// ################################################
		// ** THeREADING WAIT/SLEEP
		// ################################################

		if (this.limitscan > 0) {
			this.scannedCount++;

			if (this.scannedCount >= this.limitscan) {
				this.scannedCount = 0;
				try {
					synchronized (Thread.currentThread()) {
						Thread.currentThread().wait();
					}
				} catch (final InterruptedException e) {
					e.printStackTrace();
				} catch (final IllegalMonitorStateException e) {
					e.printStackTrace();
				}
			}
		}

		// ##############################################

		final List<InfoTile> mSet2 = mSet.stream().optionallyFormat(t -> this.getAllConnectedWithCapability(cap2, world, t.tile.getBlockPos(), this.filter)).reduce((List<InfoTile> t, List<InfoTile> r) -> { // Converting
			// List<List<ScannedTiles>>()
			// to
			// List<ScannedTiles>
			if (r != null && t != null)
				r.addAll(t);
			// System.out.println("T is: " + t);
			// System.out.println("R is: " + r);
			return r;
		}).orElse(new ArrayList<InfoTile>());

		mSet.addAll(mSet2);
		return mSet;
	}

	public List<InfoTile> getPassthrews() {
		this.removeMe(this.myPos);

		final List<InfoTile> retList = new ArrayList<InfoTile>();

		for (final InfoTile infoTile : this.scanned)
			if (this.isPassrhrew(infoTile))
				retList.add(infoTile);
		// scanned.clear();
		return retList;

	}

	public List<InfoTile> getObject() {

		this.removeMe(this.myPos);

		final List<InfoTile> retList = new ArrayList<InfoTile>();

		for (final InfoTile infoTile : this.scanned)
			if (!this.isPassrhrew(infoTile))
				if (this.isAllowedInFilter(infoTile))
					retList.add(infoTile);
		// scanned.clear();
		return retList;

	}

	private BlockEntity getTile(BlockPos pos, Level world, Vec3i offset) {
		BlockEntity t;

		t = world.getBlockEntity(pos.add(offset));
		/*
		 * synchronized (world) { t = world.getChunkAt(pos.add(offset)).getBlockEntity(pos.add(offset)); // world.getBlockEntity(pos.add(offset)); }
		 * 
		 */
		return t;

	}

	private boolean hasCapability(Capability<?> cap2, BlockEntity t) {

		if (t == null)
			return false;

		for (int i = 0; i < 6; i++)
			if (t.getCapability(cap2, Direction.values()[i]).isPresent())
				return true;

		return false;

	}

	private boolean isAllowedInFilter(InfoTile t) {
		return this.filter.isAllowed(t);
	}

	public boolean isDone() {

		/*
		 * if (thread == null) return false;
		 * 
		 * return thread.getState() == Thread.State.TERMINATED;
		 * 
		 */
		return true;
	}

	private boolean isPassrhrew(InfoTile t) {
		return t.isPassthrew;
	}

	private void removeMe(BlockPos myPos2) {
		final InfoTile st = this.scanned.stream().filter(t -> t.worldPosition.equals(myPos2)).findFirst().orElse(null);
		if (st != null)
			this.scanned.remove(st);
	}

	/**
	 * Background thread scanner, use this for normal scans, for gui list use {@link #scanForConnectedTilesSTA}
	 *
	 * @param types        List of classes we will scan for, if you have passthrew in the filter, they must be included here or they will be skipped
	 * @param world
	 * @param position     Initial position, normally the tile intializing the scan meaning you
	 * @param limitScanner Number of Blocks to scan each time the scanner is ticked, will scan all 6 sides every tick with a value of 1, 0 for no limit
	 * @param filter       Filter to be used or null for no filtering
	 * @return {@link InfoTile} list containing BlockEntity and the Localized name
	 */
	public void scanForCapability(Capability<?> cap, Level world, BlockPos position, int limitScanner, TileFilter filter) {

		// System.out.println("CALLED SCAN FROM THREAD: " + Thread.currentThread().getName());

		if (filter == null)
			filter = new TileFilter();

		this.filter = filter;
		this.cap = cap;

		this.limitscan = limitScanner;
		this.scanned = new ArrayList<InfoTile>();
		this.myPos = position;

		this.getAllConnectedWithCapability(cap, world, position, this.filter);

		/*
		 * thread = new Thread(() -> getAllConnectedWithCapability(cap, world, position, this.filter)); thread.setDaemon(false); thread.start();
		 * 
		 */
	}

	/**
	 * Should only be used for gui scans, this will lag the server for a sec in big setups<br>
	 * DO NOT USE FOR NOTMAL SCANS<br>
	 * For normal scans use {@link #scanForConnectedTiles}
	 *
	 * @param types    List of classes we will scan for
	 * @param world
	 * @param position
	 * @return {@link InfoTile} list containing BlockEntity and the Localized name
	 */
	public List<InfoTile> scanForConnectedCapabilitySTA(Capability<?> cap, Level world, BlockPos position, List<Class<?>> PassThrew) {

		this.filter = new TileFilter(new ArrayList<String>(), PassThrew, true);
		this.cap = cap;

		this.limitscan = 0;
		this.scanned = new ArrayList<InfoTile>();
		this.myPos = position;
		// System.out.println("Inventory single thread scan started..");
		this.getAllConnectedWithCapability(cap, world, position, this.filter);
		// System.out.println("Inventory single thread scan ended..");
		return this.getObject();
	}

	public void Tick() {

	}

}
