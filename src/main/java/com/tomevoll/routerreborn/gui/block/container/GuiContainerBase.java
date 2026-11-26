package com.tomevoll.routerreborn.gui.block.container;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.block.slots.GuiFurnaceResultSlot;
import com.tomevoll.routerreborn.gui.block.slots.GuiSlot;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine;
import com.tomevoll.routerreborn.util.EnergyStorageEX;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.energy.CapabilityEnergy;

public class GuiContainerBase extends AbstractContainerMenu {

	public List<GuiModuleComon>		modules		= new ArrayList<GuiModuleComon>();
	private final Inventory	playerInv;
	private final List<GuiSlot>		playerSlots	= new ArrayList<GuiSlot>();
	@SuppressWarnings("unused")
	private final BlockPos			pos;
	protected Direction				side;
	private final AbstractGuiTile	tile;
	private final Level				world;

	public GuiContainerBase(int id, BlockPos pos, Level world, Inventory inv) {
		this(id, pos, world, inv, Direction.NORTH);
	}

	public GuiContainerBase(int id, BlockPos pos, Level world, Inventory inv, Direction dir) {
		super(ModBlocks.MACHINE_CONTAINER, id);

		this.level = world;
		this.worldPosition = pos;
		this.playerInv = inv;

		final BlockEntity tile = world.getBlockEntity(pos);
		this.tile = (AbstractGuiTile) tile;

		this.direction = dir;

		if (tile instanceof AbstractContainerMenu && this.direction == null)
			((AbstractContainerMenu) tile).startOpen(inv.player);
		// Load all player slots and hide them
		// Player slots 9x3
		int i = 87;

		for (int l = 0; l < 3; ++l)
			for (int k = 0; k < 9; ++k)
				if (!world.isClientSide) // hiding also disables the slot, so make sure we dont do that on server
					this.playerSlots.add((GuiSlot) this.addSlot(new GuiSlot(inv, k + l * 9 + 9, 8 + k * 18, l * 18 + i).showTitle()));
				else
					this.playerSlots.add((GuiSlot) this.addSlot(new GuiSlot(inv, k + l * 9 + 9, 8 + k * 18, l * 18 + i).hide()));

		// player slots Hotbar
		i = 143;
		for (int i1 = 0; i1 < 9; ++i1)
			if (!world.isClientSide)
				this.playerSlots.add((GuiSlot) this.addSlot(new GuiSlot(inv, i1, 8 + i1 * 18, i).showTitle()));
			else
				this.playerSlots.add((GuiSlot) this.addSlot(new GuiSlot(inv, i1, 8 + i1 * 18, i).hide()));

		// showPlayerSlots();

		// register tabs
		if (this.level.isClientSide)
			this.tile.registerClientModules(this, this.direction);
		else
			this.tile.registerServerModules(this, this.direction);

		for (final GuiModuleComon mod : this.modules) {
			mod.init(this, (AbstractGuiTile) tile, inv);
			mod.register((AbstractGuiTile) tile, this, inv);
		}

		this.addDataSlot(new DataSlot() {
			@Override
			public int get() {
				return GuiContainerBase.this.getProgress();
			}

			@Override
			public void set(int value) {

				if (tile instanceof AbstractTileMachine)
					((AbstractTileMachine) tile).updateProgress(value);
				else {

				}
			}
		});

		this.addDataSlot(new DataSlot() {
			@Override
			public int get() {
				return GuiContainerBase.this.getProgress();
			}

			@Override
			public void set(int value) {

				if (tile instanceof AbstractTileMachine)
					((AbstractTileMachine) tile).setTotalProgress(value);
				else {

				}
			}
		});

		this.addDataSlot(new DataSlot() {
			@Override
			public int get() {
				int rf = GuiContainerBase.this.getStoredRF();
				if (rf == 0)
					rf = -1;
				return rf;
			}

			@Override
			public void set(int value) {
				tile.getCapability(CapabilityEnergy.ENERGY).ifPresent(h -> ((EnergyStorageEX) h).setEnergyStoredUnchecked(value));
			}
		});

		this.addDataSlot(new DataSlot() {
			@Override
			public int get() {
				return GuiContainerBase.this.getCapacityRF();
			}

			@Override
			public void set(int value) {
				tile.getCapability(CapabilityEnergy.ENERGY).ifPresent(h -> ((EnergyStorageEX) h).setCapacityUnchecked(value));
			}
		});

		// showPlayerSlots();
	}

	@Override
	public boolean stillValid(Player playerIn) {
		return stillValid(ContainerLevelAccess.create(this.level, this.tile.getBlockPos()), playerIn, this.level.getBlockState(this.tile.getBlockPos()).getBlock());
	}

	@Override
	public void broadcastChanges() {
		super.broadcastChanges();

		for (final GuiModuleComon module : this.modules)
			module.broadcastChanges(this.playerInv, this.tile);
	}

	public int getCapacityRF() {
		return this.tile.getCapability(CapabilityEnergy.ENERGY).optionallyFormat(h -> h.getMaxEnergyStored()).orElse(0);
	}

	public Inventory getPlayerInventory() {
		return this.playerInv;
	}

	public int getProgress() {
		if (this.tile instanceof AbstractTileMachine)
			return ((AbstractTileMachine) this.tile).getProgress();
		else
			return 0;
	}

	public int getStoredRF() {
		return this.tile.getCapability(CapabilityEnergy.ENERGY).optionallyFormat(h -> h.getEnergyStored()).orElse(0);
	}

	public IFakeInventory getTileFakeInventory() {
		return this.tile;
	}

	public AbstractContainerMenu getTileInventory() {
		return (AbstractContainerMenu) this.tile;
	}

	public int getProgress() {
		if (this.tile instanceof AbstractTileMachine)
			return ((AbstractTileMachine) this.tile).getProgress();
		else
			return 0;
	}

	// public List<GuiModule> getModules()
	// {
	// return this.modules;
	// }

	// Hide and disable player inventory slots
	public void hidePlayerSlots() {
		for (final GuiSlot slot : this.playerSlots)
			slot.hide();
	}

	@Override
	public void removed(Player playerIn) {
		super.removed(playerIn);
		if (this.tile instanceof AbstractContainerMenu && this.direction == null)
			((AbstractContainerMenu) this.tile).stopOpen(playerIn);
	}

	public void onNetworkMessage(int id, int value, String sender, String value2) {
		for (final GuiModuleComon mod : this.modules)
			if (mod.getModuleID().equalsIgnoreCase(sender)) {
				mod.onNetworkMessage(id, value, value2);
				break;
			}
	}

	public void registerModule(GuiModuleComon module) {

		this.modules.add(module);
	}

	public int registerSlot(GuiFurnaceResultSlot slot) {
		return this.addSlot(slot).index;
	}

	public int registerSlot(GuiSlot slot) {
		return this.addSlot(slot).index;

	}

	// Show and enable player inventory slots
	public void showPlayerSlots() {
		for (final GuiSlot slot : this.playerSlots)
			slot.showTitle();
	}

	@Override
	public ItemStack clicked(int slotId, int dragType, ClickType clickTypeIn, Player player) {
		// if(clickTypeIn == ClickType.QUICK_MOVE && !canshiftmoveitems)
		// if(!isSlotinRange(slotId))
		// return ItemStack.EMPTY;

		return super.clicked(slotId, dragType, clickTypeIn, player);

	}

	/*
	 * private boolean isSlotinRange(int slot) { int slotid = this.slots.get(slot).index; slotid = slotid - playerInv.items.size();
	 * 
	 * if(slotid >= 0) { if(slotid >= tile.getContainerSize(-1)) return false;
	 * 
	 * 
	 * }
	 * 
	 * return true;
	 * 
	 * //if( playerInv.items.size() > slotid) return true;
	 * 
	 * 
	 * 
	 * // if(index >= tile.getContainerSize(-1) + playerInv.getContainerSize())
	 * 
	 * 
	 * //return false; }
	 */
	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		// if(!isSlotinRange(index))
		// return ItemStack.EMPTY;

		// if(!canshiftmoveitems) return ItemStack.EMPTY;

		try {
			// if last machine slot is 17, endInv is 18
			final int	playerStart	= 0;
			final int	playerEnd	= 35;								// 53 = 17 + 36
			// player is 18 to 53
			// TILE is [0, 17]
			ItemStack	itemstack	= ItemStack.EMPTY;
			final Slot	slot		= this.slots.get(index);
			if (slot != null && slot.hasItem()) {
				final ItemStack stack = slot.getItem();
				itemstack = stack.copy();
				if (index > playerEnd) {
					if (!this.moveItemStackTo(stack, playerEnd - 8, playerEnd + 1, false))
						if (!this.moveItemStackTo(stack, playerStart, playerEnd + 1, false))
							return ItemStack.EMPTY;

				} else if (index <= playerEnd && !this.moveItemStackTo(stack, playerEnd + 1, playerEnd + 1 + this.tile.getContainerSize(-1), false))
					return ItemStack.EMPTY;
				if (stack.isEmpty())
					slot.set(ItemStack.EMPTY);
				else
					slot.setChanged();
				if (stack.getCount() == itemstack.getCount())
					return ItemStack.EMPTY;
				slot.onTake(playerIn, itemstack);
			}
			return itemstack;
		} catch (final Exception e) {
			// ModCyclic.LOGGER.error("Shift click error", e);
			return ItemStack.EMPTY;
		}
	}

}
