package com.tomevoll.routerreborn.gui.framework;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;

/**
 * Slot owned by a module (or by the shared player inventory when {@link #module} is null).
 * It is only active while its module's tab is shown.
 */
public class ModuleSlot extends Slot {
	@Nullable GuiModule						module;
	private boolean							outputOnly;
	private @Nullable Predicate<ItemStack>	filter;
	private int								maxStack	= -1;
	boolean									playerSlot;
	ModularMenu								menu;

	public ModuleSlot(Container container, int index, int x, int y) {
		super(container, index, x, y);
	}

	public ModuleSlot outputOnly() {
		this.outputOnly = true;
		return this;
	}

	public ModuleSlot filter(Predicate<ItemStack> filter) {
		this.filter = filter;
		return this;
	}

	public ModuleSlot maxStackSize(int max) {
		this.maxStack = max;
		return this;
	}

	@Override
	public boolean isActive() {
		if (this.menu == null)
			return true;
		if (this.playerSlot)
			return this.menu.isPlayerInventoryShown();
		return this.module != null && this.module.isActive();
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		if (!this.isActive() || this.outputOnly)
			return false;
		if (this.filter != null && !this.filter.test(stack))
			return false;
		return this.container.canPlaceItem(this.getContainerSlot(), stack);
	}

	@Override
	public boolean mayPickup(Player player) {
		return this.isActive() && super.mayPickup(player);
	}

	@Override
	public int getMaxStackSize() {
		return this.maxStack > 0 ? this.maxStack : super.getMaxStackSize();
	}

	public @Nullable GuiModule getModule() {
		return this.module;
	}

	public boolean isPlayerSlot() {
		return this.playerSlot;
	}
}
