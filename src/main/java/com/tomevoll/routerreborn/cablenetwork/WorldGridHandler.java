package com.tomevoll.routerreborn.cablenetwork;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.tomevoll.routerreborn.tileentity.TileConduit;
import com.tomevoll.routerreborn.tileentity.TileEntityRouter;

import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.LevelEvent;

/** Per-level conduit networks (by network UUID) and loaded routers. Server side only. */
public class WorldGridHandler {
	public static Map<Level, Map<String, Grid>>			grid	= new HashMap<>();
	public static Map<Level, List<TileEntityRouter>>	routers	= new HashMap<>();

	public static Map<String, Grid> getGrid(Level level) {
		return grid.computeIfAbsent(level, l -> new HashMap<>());
	}

	public static int getGridSize(Level level, UUID id) {
		final Grid g = getGrid(level).get(id.toString());
		return g == null ? 0 : g.getDimensions();
	}

	public static void joinNetworks(Level level, UUID netu1, UUID netu2) {
		final Grid net1 = getGrid(level).get(netu1.toString());
		final Grid net2 = getGrid(level).get(netu2.toString());
		if (net1 == null || net2 == null)
			return;

		Grid target;
		Grid source;
		UUID uidTarget;
		UUID uidSource;

		if (net1.getDimensions() < net2.getDimensions()) {
			source = net1;
			target = net2;
			uidTarget = netu2;
			uidSource = netu1;
		} else {
			source = net2;
			target = net1;
			uidTarget = netu1;
			uidSource = netu2;
		}

		// Move outputs
		for (final TileConduit entry : source.output)
			entry.setNetworkID(uidTarget);
		target.output.addAll(source.output);
		source.output.clear();

		// Move inputs
		for (final TileConduit entry : source.input)
			entry.setNetworkID(uidTarget);
		target.input.addAll(source.input);
		source.input.clear();

		// Move cable
		for (final TileConduit entry : source.cable)
			entry.setNetworkID(uidTarget);
		target.cable.addAll(source.cable);
		source.cable.clear();

		getGrid(level).remove(uidSource.toString());
	}

	public static void registerRouter(Level level, TileEntityRouter tile) {
		final List<TileEntityRouter> list = routers.computeIfAbsent(level, l -> new ArrayList<>());
		if (!list.contains(tile))
			list.add(tile);
	}

	public static void setGrid(Level level, Map<String, Grid> map) {
		grid.put(level, map);
	}

	public static void unRegisterRouter(Level level, TileEntityRouter tile) {
		final List<TileEntityRouter> list = routers.get(level);
		if (list != null)
			list.remove(tile);
	}

	public static void worldUnload(LevelEvent.Unload e) {
		if (e.getLevel() instanceof Level level) {
			grid.remove(level);
			routers.remove(level);
		}
	}
}
