package com.tomevoll.routerreborn.tileentity.abstracttiles;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.iface.IConnector;
import com.tomevoll.routerreborn.iface.IFilter;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** One side of a conduit: connection type, forced-off flag, redstone mode and installed upgrades. */
public abstract class AbstractConduitConnector implements IFilter, IConnector {
	public boolean					BANDWIDTH_UPGRADE	= false;
	private int						connectionType		= 0;
	protected boolean				forced				= false;
	public int						redstoneMode		= 0;
	public boolean					SPEED_UPGRADE		= false;
	protected @Nullable BlockEntity	tile;

	protected static void drop(BlockEntity conduit, ItemStack stack) {
		final Level level = conduit.getLevel();
		if (level == null || level.isClientSide())
			return;
		final BlockPos p = conduit.getBlockPos();
		Containers.dropItemStack(level, p.getX(), p.getY(), p.getZ(), stack);
	}

	private static ItemStack stackOf(Item item) {
		return new ItemStack(item);
	}

	public boolean dropUpgrades(BlockEntity conduit) {
		boolean isChanged = false;
		if (this.SPEED_UPGRADE) {
			drop(conduit, stackOf(ModBlocks.ITEM_SPEED.get()));
			isChanged = true;
			this.SPEED_UPGRADE = false;
		}

		if (this.BANDWIDTH_UPGRADE) {
			drop(conduit, stackOf(ModBlocks.ITEM_BANDWIDTH.get()));
			isChanged = true;
			this.BANDWIDTH_UPGRADE = false;
		}
		return isChanged;
	}

	@Override
	public int getConnectionType(boolean ignoreForced) {
		return (!this.forced || ignoreForced) ? this.connectionType : 0;
	}

	@Override
	public boolean getForced() {
		return this.forced;
	}

	@Override
	public int getRedstoneMode() {
		return this.redstoneMode;
	}

	@Override
	public void load(ValueInput in) {
		this.forced = in.getBooleanOr("forced", false);
		this.connectionType = in.getIntOr("connectionType", 0);
		this.redstoneMode = in.getIntOr("redstoneMode", 0);
		this.SPEED_UPGRADE = in.getBooleanOr("speedupgrade", this.SPEED_UPGRADE);
		this.BANDWIDTH_UPGRADE = in.getBooleanOr("bandwidthupgrade", this.BANDWIDTH_UPGRADE);
	}

	@Override
	public void save(ValueOutput out) {
		out.putBoolean("forced", this.forced);
		out.putInt("connectionType", this.connectionType);
		out.putInt("redstoneMode", this.redstoneMode);
		out.putBoolean("speedupgrade", this.SPEED_UPGRADE);
		out.putBoolean("bandwidthupgrade", this.BANDWIDTH_UPGRADE);
	}

	@Override
	public void setConnectionType(TileConduit conduit, int type) {
		this.connectionType = type;
	}

	@Override
	public void setForced(TileConduit conduit, boolean forced) {
		this.forced = forced;
	}

	@Override
	public void setRedstoneMode(int mode) {
		this.redstoneMode = mode;
	}

	/** Cached neighbour block entity on side {@code i} of the conduit at {@code pos}. */
	public @Nullable BlockEntity getTile(BlockPos pos, int i, Level level) {
		if (this.tile == null || this.tile.isRemoved())
			this.tile = level.getBlockEntity(pos.relative(Direction.from3DDataValue(i)));
		return this.tile;
	}

	/** Removes the upgrade belonging to a GUI tab ("speed"/"bandwidth") and drops its item. */
	public void uninstallUpgrade(String moduleID, BlockEntity conduit) {
		if (moduleID.equalsIgnoreCase("speed")) {
			if (this.SPEED_UPGRADE) {
				drop(conduit, stackOf(ModBlocks.ITEM_SPEED.get()));
				this.SPEED_UPGRADE = false;
				conduit.setChanged();
			}
		} else if (moduleID.equalsIgnoreCase("bandwidth"))
			if (this.BANDWIDTH_UPGRADE) {
				drop(conduit, stackOf(ModBlocks.ITEM_BANDWIDTH.get()));
				this.BANDWIDTH_UPGRADE = false;
				conduit.setChanged();
			}
	}
}
