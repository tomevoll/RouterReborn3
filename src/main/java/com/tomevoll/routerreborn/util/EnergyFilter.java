package com.tomevoll.routerreborn.util;

import java.util.List;

import com.tomevoll.routerreborn.iface.IEnergyWrapper;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractConduitConnector;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

/** Energy conduit side: exposes an {@link IEnergyStorage} for that face that forwards to the conduit. */
public class EnergyFilter extends AbstractConduitConnector implements IEnergyStorage {

	final Direction								dir;
	private final LazyOptional<IEnergyStorage>	energyCapability;
	private final IEnergyWrapper				wrapper;

	public EnergyFilter(Direction dir, IEnergyWrapper energyTile) {
		this.wrapper = energyTile;
		this.dir = dir;
		this.energyCapability = LazyOptional.of(() -> this);
	}

	public LazyOptional<IEnergyStorage> getEnergyCapability() {
		return this.energyCapability;
	}

	/** Called from the block entity's setRemoved(). */
	public void invalidate() {
		this.energyCapability.invalidate();
	}

	@Override
	public boolean canExtract() {
		return this.wrapper.canExtract(this.dir);
	}

	@Override
	public boolean canReceive() {
		return this.wrapper.canReceive(this.dir);
	}

	@Override
	public boolean checkFilter(ItemStack item) {
		return false;
	}

	@Override
	public int checkKeepStock(ItemStack item, List<ItemStack> itemsOrg) {
		return 0;
	}

	@Override
	public int extractEnergy(int maxExtract, boolean simulate) {
		return this.wrapper.extractEnergy(maxExtract, this.dir, simulate);
	}

	@Override
	public int getEnergyStored() {
		return this.wrapper.getEnergyStored(this.dir);
	}

	@Override
	public boolean getKeepStock() {
		return false;
	}

	@Override
	public int getMaxEnergyStored() {
		return this.wrapper.getMaxEnergyStored(this.dir);
	}

	@Override
	public ItemStack getSlot(int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public int getSlotCount() {
		return 0;
	}

	@Override
	public boolean getUseMeta() {
		return false;
	}

	@Override
	public boolean getUseOreDict() {
		return false;
	}

	@Override
	public boolean getWhiteList() {
		return false;
	}

	@Override
	public int receiveEnergy(int maxReceive, boolean simulate) {
		return this.wrapper.receiveEnergy(maxReceive, this.dir, simulate);
	}

	@Override
	public void setKeepStock(boolean isKeepStock) {
	}

	@Override
	public void setSlot(int slot, ItemStack stack) {
	}

	@Override
	public void setUseMeta(boolean useMeta) {
	}

	@Override
	public void setUseOreDict(boolean useOreDict) {
	}

	@Override
	public void setWhiteList(boolean whiteList) {
	}
}
