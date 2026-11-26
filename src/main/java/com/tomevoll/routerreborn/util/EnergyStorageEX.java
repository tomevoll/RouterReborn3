package com.tomevoll.routerreborn.util;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraftforge.energy.EnergyStorage;

/** Forge energy storage with unchecked setters (machines / GUI sync) and save/load under "energyStorage". */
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
		this.energy = Math.min(this.capacity, this.energy + amount);
	}

	public void useEnergyUnchecked(int amount) {
		this.energy = Math.max(0, this.energy - amount);
	}

	public void setCapacityUnchecked(int val) {
		this.capacity = val;
	}

	public void setEnergyStoredUnchecked(int rf) {
		this.energy = rf;
	}

	public void readNBT(ValueInput in) {
		in.child("energyStorage").ifPresent(en -> {
			this.energy = en.getIntOr("energy", this.energy);
			this.capacity = en.getIntOr("capacity", this.capacity);
			this.maxExtract = en.getIntOr("maxExtract", this.maxExtract);
			this.maxReceive = en.getIntOr("maxReceive", this.maxReceive);
		});
	}

	public void writeNBT(ValueOutput out) {
		final ValueOutput en = out.child("energyStorage");
		en.putInt("energy", this.energy);
		en.putInt("capacity", this.capacity);
		en.putInt("maxExtract", this.maxExtract);
		en.putInt("maxReceive", this.maxReceive);
	}
}
