package com.tomevoll.routerreborn.tileentity;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.cablenetwork.Grid;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilter;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstone;
import com.tomevoll.routerreborn.gui.block.modules.ModuleText;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.items.IUpgradable;
import com.tomevoll.routerreborn.util.ItemFilter;
import com.tomevoll.routerreborn.util.TransferHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

public class TileItemConduit extends TileConduit implements IUpgradable, IGuiRedstoneTile {

	private static final int TRANSFER_LIMIT = 2;

	public TileItemConduit(BlockPos pos, BlockState state) {
		super(ModBlocks.ITEM_CONDUIT_TILE.get(), pos, state);
		this._connection = new ItemFilter[6];
		for (int i = 0; i < 6; i++)
			this._connection[i] = new ItemFilter();
	}

	private ItemFilter filter(int side) {
		return (ItemFilter) this._connection[side];
	}

	// ---- per-side filter slots (IFakeInventory) --------------------------------------------------------------

	@Override
	public ItemStack decrStackSize(int index, int count, int side) {
		return this._connection[side].getSlot(index).split(count);
	}

	@Override
	public int getMaxStackSize(int side) {
		return 64;
	}

	@Override
	public int getContainerSize(int side) {
		return this._connection[side].getSlotCount();
	}

	@Override
	public ItemStack getItem(int index, int side) {
		return this._connection[side].getSlot(index);
	}

	@Override
	public ItemStack removeItemNoUpdate(int index, int side) {
		this._connection[side].setSlot(index, ItemStack.EMPTY);
		return ItemStack.EMPTY;
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
		this._connection[side].setSlot(index, stack.copy());
	}

	@Override
	public void setChanged(int side) {
		this.setChanged();
	}

	@Override
	public void dropExtraItems() {
		for (int i = 0; i < 6; i++) {
			this.filter(i).dropItems(this);
			this._connection[i].dropUpgrades(this);
		}
	}

	@Override
	protected int getConnectionTypeTo(BlockEntity tile, Direction side) {
		if (tile instanceof TileItemConduit)
			return CONNECTOR_CABLE;
		if (tile.getCapability(ForgeCapabilities.ITEM_HANDLER, side).isPresent())
			return CONNECTOR_INPUT;
		return CONNECTOR_NONE;
	}

	// ---- redstone --------------------------------------------------------------------------------------------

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

	// ---- GUI -------------------------------------------------------------------------------------------------

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		super.registerModules(modules, side, player);
		if (side == null)
			return;
		modules.add(new ModuleItemFilter(side));
		if (this._connection[side.ordinal()].BANDWIDTH_UPGRADE)
			modules.add(new ModuleText(new ItemStack(ModBlocks.ITEM_BANDWIDTH.get()), "Will transfer a stack at the time.", "bandwidth", side).setRemovable(true));
		if (this._connection[side.ordinal()].SPEED_UPGRADE)
			modules.add(new ModuleText(new ItemStack(ModBlocks.ITEM_SPEED.get()), "Will extract every 2 ticks instead of 4", "speed", side).setRemovable(true));
		modules.add(new ModuleRedstone(this, side));
	}

	/** Uninstall button of the "speed"/"bandwidth" tab: drop the upgrade item. */
	@Override
	public void removeModule(GuiModule module, @Nullable Direction side, Player player) {
		if (side == null)
			return;
		this._connection[side.ordinal()].uninstallUpgrade(module.getId(), this);
		this.setChanged();
		this.syncToClients();
	}

	// ---- upgrades --------------------------------------------------------------------------------------------

	@Override
	public UPGRADEINSTALLSTATE onUpgradeUsed(Item item, @Nullable Direction side) {
		if (side == null)
			return UPGRADEINSTALLSTATE.NOT_VALID;
		final ItemFilter con = this.filter(side.ordinal());
		final boolean speed = item == ModBlocks.ITEM_SPEED.get();
		final boolean bandwidth = item == ModBlocks.ITEM_BANDWIDTH.get();
		if (!speed && !bandwidth)
			return UPGRADEINSTALLSTATE.NOT_VALID;

		if (speed ? con.SPEED_UPGRADE : con.BANDWIDTH_UPGRADE)
			return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
		if (con.getConnectionType(false) != CONNECTOR_INPUT)
			return UPGRADEINSTALLSTATE.NOT_EXTRACT_MODE;

		if (speed)
			con.SPEED_UPGRADE = true;
		else
			con.BANDWIDTH_UPGRADE = true;
		this.setChanged();
		this.syncToClients();
		return UPGRADEINSTALLSTATE.INSTALL_OK;
	}

	// ---- transfer --------------------------------------------------------------------------------------------

	/** Inserts into this conduit's output sides (round robin from the last output side); returns what was inserted. */
	public ItemStack insertToAny(ItemStack stackOrg, boolean simulate) {
		ItemStack stack = stackOrg.copy();

		int current = this.lastOutputSide;
		for (int i = 0; i < 6; i++) {
			if (this._connection[current].getConnectionType(false) == CONNECTOR_OUTPUT && this.checkRedstone(current) && this._connection[current].checkFilter(stack)) {
				final IItemHandler handler = this.getConnectorCapability(ForgeCapabilities.ITEM_HANDLER, Direction.values()[current]).orElse(null);
				if (handler != null)
					if (this._connection[current].getKeepStock()) {
						final int res = this._connection[current].checkKeepStock(stack, TransferHelper.getContentOfInventory(handler));
						if (res > 0)
							stack = TransferHelper.insertStackToAny(handler, stack.copy(), res, simulate);
					} else
						stack = TransferHelper.insertStackToAny(handler, stack.copy(), stack.getCount(), simulate);
			}

			current++;
			if (current > 5)
				current = 0;
			if (stack.isEmpty())
				break;
		}

		final ItemStack toRet = stackOrg.copy();
		toRet.setCount(stackOrg.getCount() - (stack.isEmpty() ? 0 : stack.getCount()));
		return toRet;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level == null || this.level.isClientSide())
			return;
		final boolean fast = this.currentSide == -1 || this._connection[this.currentSide].SPEED_UPGRADE;
		if (this.level.getGameTime() % (fast ? 2 : 4) != 0)
			return;

		this.nextOutputSide();
		this.nextSide();

		if (!this.checkRedstone(this.currentSide))
			return;
		if (this._connection[this.currentSide].getConnectionType(false) != CONNECTOR_INPUT)
			return;
		if (this.currentOutputIndex == -1)
			return;

		final Grid grid = this.getGrid();
		if (grid == null || grid.output == null || grid.output.isEmpty())
			return;
		if (this.currentOutputIndex >= grid.output.size())
			return;

		final IItemHandler handler = this.getConnectorCapability(ForgeCapabilities.ITEM_HANDLER, Direction.values()[this.currentSide]).orElse(null);
		if (handler == null)
			return;

		final ItemFilter filter = this.filter(this.currentSide);
		TileItemConduit target = null;
		boolean currentCanExtract = false;
		final int startindx = this.currentOutputIndex;

		while (!currentCanExtract) {
			target = (TileItemConduit) grid.output.get(this.currentOutputIndex);
			currentCanExtract = TransferHelper.CanExtractFrom(handler, ItemStack.EMPTY, -1, filter, target);

			if (!currentCanExtract)
				this.nextOutput();
			if (this.currentOutputIndex == startindx || this.currentOutputIndex < 0)
				break;
		}

		if (currentCanExtract) {
			ItemStack extracted = TransferHelper.ExtractFrom(handler, ItemStack.EMPTY, -1, filter, filter.BANDWIDTH_UPGRADE ? 64 : TRANSFER_LIMIT, true, target);
			final ItemStack result = target.insertToAny(extracted.copy(), true);
			if (!result.isEmpty()) {
				extracted = TransferHelper.ExtractFrom(handler, result.copy(), -1, filter, result.getCount(), false, target);
				target.insertToAny(extracted.copy(), false);
			}
		}
	}
}
