package com.tomevoll.routerreborn.tileentity;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.iface.IStorageController;
import com.tomevoll.routerreborn.iface.IStorageNode;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

/** Conduit that links routers/controllers to inventories; no GUI and no wrench interaction. */
public class TileRouterConduit extends TileConduit {

	final List<IStorageController> controllers = new ArrayList<>();

	public TileRouterConduit(BlockPos pos, BlockState state) {
		super(ModBlocks.ROUTER_CONDUIT_TILE.get(), pos, state);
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
		if (tile instanceof TileRouterConduit)
			return CONNECTOR_CABLE;
		if (tile.getCapability(ForgeCapabilities.ITEM_HANDLER, side.getOpposite()).isPresent())
			return CONNECTOR_INPUT;
		return CONNECTOR_NONE;
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return false;
	}

	@Override
	public void setRemoved() {
		for (final IStorageController controller : this.controllers)
			controller.unloadCableNode(this.worldPosition);
		super.setRemoved();
	}

	@Override
	public void TileNeighborChanged(BlockPos target, @Nullable BlockEntity changed) {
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
	public void wrenchedConnector(Direction side, boolean isSneaking) {
		// don't call super, we don't want to change from input to output
	}

	@Override
	public void wrenchedCore(Direction face, boolean isSneaking) {
	}
}
