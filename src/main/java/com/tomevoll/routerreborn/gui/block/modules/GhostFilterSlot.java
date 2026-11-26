package com.tomevoll.routerreborn.gui.block.modules;

import com.tomevoll.routerreborn.gui.framework.ModuleSlot;
import com.tomevoll.routerreborn.util.ItemFilter;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Ghost filter slot of one face in {@link ModuleSideConfig}, backed by that face's {@link ItemFilter} of an
 * {@link ISideFilterTile}: active only while that face is selected and its filter is shown. Vanilla clicks can neither
 * put items in nor take them out (max stack 1 also stops shift-click merging); the view sets and clears the slot through
 * {@link ModuleSideConfig#ACTION_GHOST}, which stores a copy of the carried item.
 */
public class GhostFilterSlot extends ModuleSlot {
	private final ModuleSideConfig	config;
	private final int				face;

	public GhostFilterSlot(ModuleSideConfig config, ISideFilterTile tile, int index, int x, int y, int face) {
		super(new FilterContainer(tile, Direction.from3DDataValue(face)), index, x, y);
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

	/** The 9 slots of one face's filter as a vanilla {@link Container} (only used for display / slot sync). */
	private static final class FilterContainer implements Container {
		private final ISideFilterTile	tile;
		private final Direction			face;

		FilterContainer(ISideFilterTile tile, Direction face) {
			this.tile = tile;
			this.face = face;
		}

		private ItemFilter filter() {
			return this.tile.getSideFilter(this.face);
		}

		@Override
		public int getContainerSize() {
			return this.filter().getSlotCount();
		}

		@Override
		public boolean isEmpty() {
			for (int i = 0; i < this.getContainerSize(); i++)
				if (!this.getItem(i).isEmpty())
					return false;
			return true;
		}

		@Override
		public ItemStack getItem(int slot) {
			return slot >= 0 && slot < this.getContainerSize() ? this.filter().getSlot(slot) : ItemStack.EMPTY;
		}

		@Override
		public ItemStack removeItem(int slot, int count) {
			return this.removeItemNoUpdate(slot);
		}

		@Override
		public ItemStack removeItemNoUpdate(int slot) {
			final ItemStack old = this.getItem(slot);
			this.setItem(slot, ItemStack.EMPTY);
			return old;
		}

		@Override
		public void setItem(int slot, ItemStack stack) {
			if (slot >= 0 && slot < this.getContainerSize()) {
				this.filter().setSlot(slot, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
				this.setChanged();
			}
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}

		@Override
		public void setChanged() {
			this.tile.onSideFilterChanged(this.face);
		}

		@Override
		public boolean stillValid(Player player) {
			return true;
		}

		@Override
		public void clearContent() {
			for (int i = 0; i < this.getContainerSize(); i++)
				this.filter().setSlot(i, ItemStack.EMPTY);
		}
	}
}
