package com.tomevoll.routerreborn.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.energy.EnergyStorage;

public class EnergyStorageEX extends EnergyStorage {

	public EnergyStorageEX(int capacity) {
		super(capacity);
	}

	public EnergyStorageEX(int capacity, int maxTransfer) {
		super(capacity, maxTransfer);
	}

	public EnergyStorageEX(int capacity, int maxReceive, int maxExtract) {
		super(capacity, maxReceive, maxExtract);
	}

	public EnergyStorageEX(int capacity, int maxReceive, int maxExtract, int energy) {
		super(capacity, maxReceive, maxExtract, energy);
	}

	public void addEnergyUnchecked(int amount) {
		this.energy = this.energy + amount;
		if (this.energy > this.capacity)
			this.energy = this.capacity;
	}

	public void readNBT(CompoundTag compound) {
		if (compound.contains("energyStorage")) {
			final CompoundTag en = compound.getCompound("energyStorage");
			this.energy = en.getInt("energy");
			this.capacity = en.getInt("capacity");
			this.maxExtract = en.getInt("maxExtract");
			this.maxReceive = en.getInt("maxReceive");
		}
	}

	public void setCapacityUnchecked(int val) {
		this.capacity = val;
	}

	public void setEnergyStoredUnchecked(int rf) {
		this.energy = rf;
	}

	public void useEnergyUnchecked(int amount) {
		this.energy = this.energy - amount;
		if (this.energy < 0)
			this.energy = 0;
	}

	public CompoundTag fillDefaultJigsawNBT(CompoundTag compound) {
		final CompoundTag en = new CompoundTag();
		en.putInt("energy", this.energy);
		en.putInt("capacity", this.capacity);
		en.putInt("maxExtract", this.maxExtract);
		en.putInt("maxReceive", this.maxReceive);
		compound.put("energyStorage", en);
		return compound;
	}
}
