package com.tomevoll.routerreborn.iface;

import net.minecraft.core.Direction;

public interface IEnergyWrapper {
	boolean canExtract(Direction dir);

	boolean canReceive(Direction dir);

	int extractEnergy(int maxExtract, Direction dir, boolean simulate);

	int getEnergyStored(Direction dir);

	int getMaxEnergyStored(Direction dir);

	int receiveEnergy(int maxReceive, Direction dir, boolean simulate);
}
