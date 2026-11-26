package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.cablenetwork.Grid;
import com.tomevoll.routerreborn.cablenetwork.WorldGridHandler;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneServer;
import com.tomevoll.routerreborn.iface.IEnergyWrapper;
import com.tomevoll.routerreborn.util.EnergyFilter;

import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

public class TileEnergyConduit extends TileConduit implements IEnergyWrapper, IGuiRedstoneTile {

	public TileEnergyConduit() {
		super(ModBlocks.ENERGY_CONDUIT_TILE);
		this._connection = new EnergyFilter[6];
		for (int i = 0; i < 6; i++)
			this._connection[i] = new EnergyFilter(Direction.values()[i], this);
	}

	@Override
	public boolean canExtract(Direction dir) {
		return false;
	}

	@Override
	public boolean canReceive(Direction dir) {
		return this._connection[dir.getIndex()].getConnectionType(false) == CONNECTOR_INPUT;
	}

	@Override
	public ItemStack decrStackSize(int index, int count, int side) {
		return null;
	}

	@Override
	public void dropExtraItems() {
	}

	@Override
	public int extractEnergy(int maxExtract, Direction dir, boolean simulate) {
		return 0;
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
		if (!this.removed && side != null && cap == CapabilityEnergy.ENERGY)
			return (LazyOptional<T>) ((EnergyFilter) this._connection[side.getIndex()]).energyCapability;

		return super.getCapability(cap, side);
	}

	@Override
	protected int getConnectionTypeTo(BlockEntity tile, Direction side) {
		if (tile instanceof TileEnergyConduit)
			return CONNECTOR_CABLE;

		final LazyOptional<IEnergyStorage> cap = tile.getCapability(CapabilityEnergy.ENERGY, side);
		if (cap.isPresent()) {
			final IEnergyStorage handler = cap.orElse(null);

			if (handler.canExtract())
				return CONNECTOR_INPUT;
			else
				return CONNECTOR_OUTPUT;
		}

		return CONNECTOR_NONE;
	}

	@Override
	public boolean getDestroyFluid() {
		return false;
	}

	@Override
	public int getEnergyStored(Direction dir) {
		return 0;
	}

	@Override
	public int getMaxStackSize(int side) {
		return 0;
	}

	@Override
	public int getMaxEnergyStored(Direction dir) {
		return 20000;
	}

	@Override
	public int getRedstoneMode(Direction side) {
		return this._connection[side.getIndex()].getRedstoneMode();
	}

	@Override
	public int getContainerSize(int side) {
		return 0;
	}

	@Override
	public ItemStack getItem(int index, int side) {
		return null;
	}

	@Override
	public void setChanged(int side) {
	}

	public static final Direction[] dirs = Direction.values();

	public int outputToAny(int amount, boolean simulate) {
		int	maxEnergy	= 0;
		int	count		= 0;
		int	maxOut		= amount;

		for (int i = 0; i < this._connection.length; i++) {
			EnergyFilter	con		= (EnergyFilter) this._connection[i];
			BlockEntity		tile	= con.getTile(pos, i, world);			// this.level.getBlockEntity(this.worldPosition.add(Direction.values()[i].getNormal()));
			if (con != null && tile != null && con.getConnectionType(false) == CONNECTOR_OUTPUT && this.checkRedstone(i)) {
				final LazyOptional<IEnergyStorage>	storage	= tile.getCapability(CapabilityEnergy.ENERGY, dirs[i].getOpposite());
				IEnergyStorage						stor	= null;

				if (storage.isPresent())
					stor = storage.resolve().get();

				if (stor != null) {
					final int tmp = stor.receiveEnergy(maxOut, true);
					if (tmp > 0) {
						count++;
						maxEnergy += tmp;
					}
				}
			}
		}

		if (simulate)
			return Math.min(maxEnergy, amount);

		if (maxEnergy == 0)
			return 0;
		maxOut = Math.min(maxEnergy, amount) / count;
		maxEnergy = 0;
		count = 0;

		for (int i = 0; i < this._connection.length; i++) {
			EnergyFilter	con		= (EnergyFilter) this._connection[i];
			BlockEntity		tile	= con.getTile(pos, i, world);			// this.level.getBlockEntity(this.worldPosition.add(Direction.values()[i].getNormal()));
			if (con != null && tile != null && con.getConnectionType(false) == CONNECTOR_OUTPUT && this.checkRedstone(i)) {
				final LazyOptional<IEnergyStorage>	storage	= tile.getCapability(CapabilityEnergy.ENERGY, dirs[i].getOpposite());
				IEnergyStorage						stor	= null;

				if (storage.isPresent())
					stor = storage.resolve().get();

				if (stor != null) {
					final int tmp = stor.receiveEnergy(maxOut, false);
					if (tmp > 0) {
						count++;
						maxEnergy += tmp;
					}
				}
			}
		}

		return maxEnergy;

	}

	Map<String, Grid>	grid;
	Grid				net;

	@Override
	public void invalidateNetwork() {
		grid = null;
		net = null;
		super.invalidateNetwork();

	}

	@Override
	public int receiveEnergy(int maxReceive, Direction dir, boolean simulate) {
		if(net == null)
			return 0;
		
		if (this.level.isClientSide)
			return 0;

		if (!this.checkRedstone(dir.getIndex()))
			return 0;

		if (maxReceive == 0)
			return 0;
		if (this._connection[dir.getIndex()].getConnectionType(false) != CONNECTOR_INPUT)
			return 0;

		if (this.getNetworkID() == null)
			return 0;

		if (net.output.size() == 0)
			return 0;

		List<TileConduit>	list		= net.output;
		int					count		= 0;
		int					maxOut		= 0;
		int					maxEnergy	= maxReceive;

		for (TileConduit entry : list) {
			TileEnergyConduit	tmp	= (TileEnergyConduit) entry;

			int					t	= tmp.outputToAny(maxEnergy, true);
			if (t > 0) {
				count++;
				maxOut += t;
			}

		}

		if (simulate)
			return Math.min(maxOut, maxReceive);

		if (maxOut == 0 || maxEnergy == 0)
			return 0;

		maxOut = Math.min(maxEnergy, maxOut) / count;
		maxEnergy = 0;
		for (final TileConduit entry : list) {
			TileEnergyConduit	tmp	= (TileEnergyConduit) entry;

			int					t	= tmp.outputToAny(maxOut, false);
			if (t > 0) {
				count++;
				maxEnergy += t;
			}

		}
		return maxEnergy;

	}

	@Override
	public void registerClientModules(GuiContainerBase container, Direction dir) {
		super.registerClientModules(container, dir);
		container.registerModule(new ModuleRedstoneClient(this, dir));
	}

	@Override
	public void RegisterRedstoneModes(ModuleRedstoneClient handler, Direction side) {
		handler.AddRedstoneMode("Ignore", REDSTONE_NONE);
		handler.AddRedstoneMode("Active High", REDSTONE_HIGH);
		handler.AddRedstoneMode("Active Low", REDSTONE_LOW);

	}

	@Override
	public void registerServerModules(GuiContainerBase container, Direction dir) {
		super.registerServerModules(container, dir);
		container.registerModule(new ModuleRedstoneServer(this, dir));
	}

	@Override
	public ItemStack removeItemNoUpdate(int index, int side) {
		return null;
	}

	@Override
	public void setDestroyFluid(boolean b) {
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
	}

	@Override
	public void tick() {

		super.tick();

		if (hasWorld() && !world.isClientSide) {
			if (world.getLevelData().getGameTime() % 20 == 0) {
				if(grid == null)
					grid = WorldGridHandler.getGrid(this.level);
				if(grid != null)
				{
					if(this.ID != null)
					if(net == null || !net.uuid.equals(this.ID))
						net = grid.get(this.getNetworkID().toString());
				}
			}
		}

	}

	@Override
	public void setRedstoneMode(int mode, Direction side) {
		this._connection[side.getIndex()].setRedstoneMode(mode);
		this.setChanged();
	}

}
