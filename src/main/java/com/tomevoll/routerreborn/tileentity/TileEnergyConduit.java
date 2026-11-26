package com.tomevoll.routerreborn.tileentity;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.cablenetwork.Grid;
import com.tomevoll.routerreborn.cablenetwork.WorldGridHandler;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstone;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.iface.IEnergyWrapper;
import com.tomevoll.routerreborn.util.EnergyFilter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

public class TileEnergyConduit extends TileConduit implements IEnergyWrapper, IGuiRedstoneTile {

	public static final Direction[]	dirs	= Direction.values();

	/** Cached grid of this conduit's network, refreshed every second. */
	private @Nullable Grid			net;

	public TileEnergyConduit(BlockPos pos, BlockState state) {
		super(ModBlocks.ENERGY_CONDUIT_TILE.get(), pos, state);
		this._connection = new EnergyFilter[6];
		for (int i = 0; i < 6; i++)
			this._connection[i] = new EnergyFilter(dirs[i], this);
	}

	@Override
	public boolean canExtract(Direction dir) {
		return false;
	}

	@Override
	public boolean canReceive(Direction dir) {
		return this._connection[dir.ordinal()].getConnectionType(false) == CONNECTOR_INPUT;
	}

	@Override
	public void dropExtraItems() {
	}

	@Override
	public int extractEnergy(int maxExtract, Direction dir, boolean simulate) {
		return 0;
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
		if (!this.isRemoved() && side != null && cap == ForgeCapabilities.ENERGY)
			return ((EnergyFilter) this._connection[side.ordinal()]).getEnergyCapability().cast();
		return super.getCapability(cap, side);
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		for (final var con : this._connection)
			((EnergyFilter) con).invalidate();
	}

	@Override
	protected int getConnectionTypeTo(BlockEntity tile, Direction side) {
		if (tile instanceof TileEnergyConduit)
			return CONNECTOR_CABLE;

		final IEnergyStorage handler = tile.getCapability(ForgeCapabilities.ENERGY, side).orElse(null);
		if (handler != null)
			return handler.canExtract() ? CONNECTOR_INPUT : CONNECTOR_OUTPUT;

		return CONNECTOR_NONE;
	}

	@Override
	public boolean getDestroyFluid() {
		return false;
	}

	@Override
	public void setDestroyFluid(boolean b) {
	}

	@Override
	public int getEnergyStored(Direction dir) {
		return 0;
	}

	@Override
	public int getMaxEnergyStored(Direction dir) {
		return 20000;
	}

	@Override
	public int getRedstoneMode(Direction side) {
		return this._connection[side.ordinal()].getRedstoneMode();
	}

	@Override
	public void setRedstoneMode(int mode, Direction side) {
		this._connection[side.ordinal()].setRedstoneMode(mode);
		this.setChanged();
	}

	@Override
	public void RegisterRedstoneModes(ModuleRedstone module, Direction side) {
		module.AddRedstoneMode("Ignore", REDSTONE_NONE);
		module.AddRedstoneMode("Active High", REDSTONE_HIGH);
		module.AddRedstoneMode("Active Low", REDSTONE_LOW);
	}

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		super.registerModules(modules, side, player);
		if (side != null)
			modules.add(new ModuleRedstone(this, side));
	}

	private @Nullable IEnergyStorage outputStorage(int i) {
		final EnergyFilter con = (EnergyFilter) this._connection[i];
		if (con.getConnectionType(false) != CONNECTOR_OUTPUT || !this.checkRedstone(i))
			return null;
		final BlockEntity tile = con.getTile(this.worldPosition, i, this.level);
		if (tile == null)
			return null;
		return tile.getCapability(ForgeCapabilities.ENERGY, dirs[i].getOpposite()).orElse(null);
	}

	/** Splits {@code amount} evenly over the output sides that accept energy. */
	public int outputToAny(int amount, boolean simulate) {
		int maxEnergy = 0;
		int count = 0;

		for (int i = 0; i < this._connection.length; i++) {
			final IEnergyStorage stor = this.outputStorage(i);
			if (stor != null) {
				final int tmp = stor.receiveEnergy(amount, true);
				if (tmp > 0) {
					count++;
					maxEnergy += tmp;
				}
			}
		}

		if (simulate)
			return Math.min(maxEnergy, amount);

		if (maxEnergy == 0)
			return 0;
		final int maxOut = Math.min(maxEnergy, amount) / count;
		maxEnergy = 0;

		for (int i = 0; i < this._connection.length; i++) {
			final IEnergyStorage stor = this.outputStorage(i);
			if (stor != null)
				maxEnergy += Math.max(0, stor.receiveEnergy(maxOut, false));
		}

		return maxEnergy;
	}

	@Override
	public void invalidateNetwork() {
		this.net = null;
		super.invalidateNetwork();
	}

	/** Energy pushed into an input side is split evenly over every output conduit of the network. */
	@Override
	public int receiveEnergy(int maxReceive, Direction dir, boolean simulate) {
		final Grid grid = this.net;
		if (grid == null || this.level == null || this.level.isClientSide())
			return 0;
		if (!this.checkRedstone(dir.ordinal()) || maxReceive == 0)
			return 0;
		if (this._connection[dir.ordinal()].getConnectionType(false) != CONNECTOR_INPUT)
			return 0;
		if (grid.output.isEmpty())
			return 0;

		final List<TileConduit> list = grid.output;
		int count = 0;
		int maxOut = 0;

		for (final TileConduit entry : list) {
			final int t = ((TileEnergyConduit) entry).outputToAny(maxReceive, true);
			if (t > 0) {
				count++;
				maxOut += t;
			}
		}

		if (simulate)
			return Math.min(maxOut, maxReceive);

		if (maxOut == 0)
			return 0;

		maxOut = Math.min(maxReceive, maxOut) / count;
		int sent = 0;
		for (final TileConduit entry : list)
			sent += Math.max(0, ((TileEnergyConduit) entry).outputToAny(maxOut, false));
		return sent;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level != null && !this.level.isClientSide() && this.level.getGameTime() % 20 == 0 && this.ID != null)
			if (this.net == null || !this.net.uuid.equals(this.ID))
				this.net = WorldGridHandler.getGrid(this.level).get(this.ID.toString());
	}
}
