package com.tomevoll.routerreborn.cablenetwork;

import com.tomevoll.routerreborn.tileentity.TileConduit;
import com.tomevoll.routerreborn.tileentity.TileEntityRouter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.world.WorldEvent;

public class WorldGridHandler {
	public static Map<Level, Map<String, Grid>>			grid	= new HashMap<Level, Map<String, Grid>>();
	public static Map<Level, List<TileEntityRouter>>	routers	= new HashMap<Level, List<TileEntityRouter>>();

	public static Map<String, Grid> getGrid(Level world) {
		Map<String, Grid> ret = grid.get(world);
		if (ret == null) {
			grid.put(world, new HashMap<String, Grid>());
			ret = grid.get(world);

		}
		return ret;
	}

	public static int getGridSize(Level world, UUID id) {
		return getGrid(world).get(id.toString()).getDimensions();
	}

	public static void joinNetworks(Level world, UUID netu1, UUID netu2) {
		final Grid	net1	= getGrid(world).get(netu1.toString());
		final Grid	net2	= getGrid(world).get(netu2.toString());
		if(net1 == null)
			return;
		if(net2 == null)
			return;
		
		Grid		target;
		Grid		source;
		UUID		uidTarget;
		UUID		uidSource;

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
		for (final TileConduit entry : source.from)
			entry.setNetworkID(uidTarget);
		target.from.addAll(source.from);
		source.from.clear();

		// Move cable
		for (final TileConduit entry : source.cable)
			entry.setNetworkID(uidTarget);
		target.cable.addAll(source.cable);
		source.cable.clear();

		getGrid(world).remove(uidSource.toString());

	}

	public static void registerRouter(Level world, TileEntityRouter tile) {
		if (!routers.containsKey(world))
			routers.put(world, new ArrayList<TileEntityRouter>());

		if (!routers.get(world).contains(tile))
			routers.get(world).add(tile);
	}

	public static void setGrid(Level world, Map<String, Grid> map) {
		grid.put(world, map);
	}

	public static void unRegisterRouter(Level world, TileEntityRouter tile) {
		if (routers.containsKey(world))
			routers.get(world).remove(tile);
	}

	public static void worldUnload(WorldEvent.Unload e) {
		grid.remove(e.getLevel());
		routers.remove(e.getLevel());
	}
}
