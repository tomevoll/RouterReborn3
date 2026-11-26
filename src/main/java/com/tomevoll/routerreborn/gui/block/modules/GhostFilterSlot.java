package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.block.slots.GuiFakeSlotFakeInventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Ghost filter slot of one face in {@link ModuleSideConfig}: active only while that face is selected and accepts input.
 * Vanilla clicks can neither put items in nor take them out (max stack 1 also stops shift-click merging); the view sets
 * and clears the slot through {@link ModuleSideConfig#ACTION_GHOST}, which stores a copy of the carried item.
 */
public class GhostFilterSlot extends GuiFakeSlotFakeInventory {
	private final ModuleSideConfig	config;
	private final int				face;

	public GhostFilterSlot(ModuleSideConfig config, IFakeInventory inventory, int index, int x, int y, int face) {
		super(inventory, index, x, y, face);
		this.config = config;
		this.face = face;
	}

	public int getFace() {
		return this.face;
	}

	@Override
	public boolean isActive() {
		return super.isActive() && this.config.isFilterShown(this.face);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return false;
	}

	@Override
	public boolean mayPickup(Player player) {
		return false;
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return 1;
	}
}
