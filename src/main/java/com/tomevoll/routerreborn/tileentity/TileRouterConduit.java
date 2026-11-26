package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.iface.IStorageController;
import com.tomevoll.routerreborn.iface.IStorageNode;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraftforge.items.CapabilityItemHandler;

public class TileRouterConduit extends TileConduit {

	List<IStorageController> controllers = new ArrayList<IStorageController>();

	public TileRouterConduit() {
		super(ModBlocks.ROUTER_CONDUIT_TILE);
		this._connection = new EmtyConduitConnector[6];
		for (int i = 0; i < 6; i++)
			this._connection[i] = new EmtyConduitConnector();
	}

	public void addController(IStorageController controller) {
		if (!this.controllers.contains(controller))
			this.controllers.add(controller);
	}

	@Override
	public void dropExtraItems() {
	}

	@Override
	protected int getConnectionTypeTo(BlockEntity tile, Direction side) {
		final boolean	isValid		= tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side.getOpposite()).isPresent();
		final boolean	isConduit	= tile instanceof TileRouterConduit;

		if (isConduit)
			return 1;

		if (isValid)
			return 2;

		return 0;
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return false;
	}

	@Override
	public void remove() {
		for (final IStorageController controller : this.controllers)
			controller.unloadCableNode(this.worldPosition);
		super.remove();
	}

	@Override
	public void TileNeighborChanged(BlockPos target, BlockEntity changed) {
		super.TileNeighborChanged(target, changed);

		if (changed instanceof IStorageNode)
			for (final IStorageController controller : this.controllers)
				controller.addStorageNode(target);
		else if (changed instanceof TileRouterConduit)
			for (final IStorageController controller : this.controllers)
				controller.addCableNode(target);
	}

	@Override
	public void wrenchedConduit(Direction side, boolean isSneaking) {

	}

	@Override
	public void wrenchedConnector(Direction side, boolean isSnakeing) {
		// dont call super, we dont want to change from input output
	}

	@Override
	public void wrenchedCore(Direction face, boolean isSneaking) {

	}
}
