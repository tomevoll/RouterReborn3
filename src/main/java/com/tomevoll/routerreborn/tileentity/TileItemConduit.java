package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.cablenetwork.Grid;
import com.tomevoll.routerreborn.cablenetwork.WorldGridHandler;
import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilterClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilterServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleTextClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleTextServer;
import com.tomevoll.routerreborn.items.IUpgradable;
import com.tomevoll.routerreborn.util.ItemFilter;
import com.tomevoll.routerreborn.util.TransferHelper;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class TileItemConduit extends TileConduit implements IUpgradable, IGuiRedstoneTile {

	private final int TRANSFER_LIMIT = 2;

	public TileItemConduit() {
		super(ModBlocks.ITEM_CONDUIT_TILE);
		this._connection = new ItemFilter[6];
		for (int i = 0; i < 6; i++)
			this._connection[i] = new ItemFilter();
	}

	@Override
	public ItemStack decrStackSize(int index, int count, int side) {

		return this._connection[side].getSlot(index).split(count);
		// return _connection[side].getSlot(index);
	}

	@Override
	public void dropExtraItems() {
		for (int i = 0; i < 6; i++) {
			((ItemFilter) this._connection[i]).dropContents(this);
			this._connection[i].dropUpgrades(this);
		}
	}

	@Override
	protected int getConnectionTypeTo(BlockEntity tile, Direction side) {
		if (tile instanceof TileItemConduit)
			return CONNECTOR_CABLE;
		if (tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side).isPresent())
			return CONNECTOR_INPUT;

		return CONNECTOR_NONE;
	}

	@Override
	public int getMaxStackSize(int side) {
		return 64;
	}

	@Override
	public int getRedstoneMode(Direction side) {
		return this._connection[side.getIndex()].getRedstoneMode();
	}

	@Override
	public int getContainerSize(int side) {
		return this._connection[side].getSlotCount();
	}

	@Override
	public ItemStack getItem(int index, int side) {
		return this._connection[side].getSlot(index);
	}

	public ItemStack insertToAny(ItemStack stackOrg, boolean simulate) {

		ItemStack	stack	= stackOrg.copy();

		int			current	= this.lastOutputSide;
		for (int i = 0; i < 6; i++) {
			if (this._connection[current].getConnectionType(false) == CONNECTOR_OUTPUT && this.checkRedstone(current))
				if (this._connection[current].checkFilter(stack)) {
					final IItemHandler handler = this.getConnectorCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[current]).orElse(null);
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
	public void setChanged(int side) {
		this.setChanged();
	}

	@Override
	public UPGRADEINSTALLSTATE onUpgradeUsed(Item item, Direction side) {
		if (item.equals(ModBlocks.ITEM_SPEED))
			if (this._connection[side.getIndex()].SPEED_UPGRADE)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			else if (this._connection[side.getIndex()].getConnectionType(false) == CONNECTOR_INPUT) {
				this._connection[side.getIndex()].SPEED_UPGRADE = true;
				this.setChanged();
				markBlockForUpdate(this.level, this.worldPosition);
				return UPGRADEINSTALLSTATE.INSTALL_OK;
			} else
				return UPGRADEINSTALLSTATE.NOT_EXTRACT_MODE;
		if (item.equals(ModBlocks.ITEM_BANDWIDTH))
			if (this._connection[side.getIndex()].BANDWIDTH_UPGRADE)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			else if (this._connection[side.getIndex()].getConnectionType(false) == CONNECTOR_INPUT) {
				this._connection[side.getIndex()].BANDWIDTH_UPGRADE = true;
				this.setChanged();
				markBlockForUpdate(this.level, this.worldPosition);
				return UPGRADEINSTALLSTATE.INSTALL_OK;
			} else
				return UPGRADEINSTALLSTATE.NOT_EXTRACT_MODE;

		return UPGRADEINSTALLSTATE.NOT_VALID;

	}

	@Override
	public void registerClientModules(GuiContainerBase container, Direction dir) {
		super.registerClientModules(container, dir);
		container.registerModule(new ModuleItemFilterClient(dir));
		if (this._connection[dir.getIndex()].BANDWIDTH_UPGRADE == true)
			container.registerModule(new ModuleTextClient(new ItemStack(ModBlocks.ITEM_BANDWIDTH), "Will transfer a stack at the time.", "bandwidth", dir).setCanUninstall(true));
		if (this._connection[dir.getIndex()].SPEED_UPGRADE == true)
			container.registerModule(new ModuleTextClient(new ItemStack(ModBlocks.ITEM_SPEED), "Will extract every 2 ticks instead of 4", "speed", dir).setCanUninstall(true));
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
		container.registerModule(new ModuleItemFilterServer(dir));
		if (this._connection[dir.getIndex()].BANDWIDTH_UPGRADE)
			container.registerModule(new ModuleTextServer("bandwidth", dir).setCanUninstall(true));
		if (this._connection[dir.getIndex()].SPEED_UPGRADE)
			container.registerModule(new ModuleTextServer("speed", dir).setCanUninstall(true));
		container.registerModule(new ModuleRedstoneServer(this, dir));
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
	public void setRedstoneMode(int mode, Direction side) {
		this._connection[side.getIndex()].setRedstoneMode(mode);
		this.setChanged();
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level.isClientSide && this.level.getLevelData().getGameTime() % (this.direction == -1 || this._connection[this.direction].SPEED_UPGRADE ? 2 : 4) == 0) {
			IItemHandler	handler		= null;
			ItemStack		extracted	= ItemStack.EMPTY;

			this.nextOutputSide();
			this.nextSide();

			if (!this.checkRedstone(this.direction))
				return;
			if (this._connection[this.direction].getConnectionType(false) != CONNECTOR_INPUT)
				return;

			if (this.currentOutputIndex == -1)
				return;

			final Grid grid = WorldGridHandler.getGrid(this.level).get(this.getNetworkID().toString());
			if (grid == null || grid.output == null || grid.output.size() == 0)
				return;
			if (this.currentOutputIndex >= grid.output.size())
				return;

			handler = this.getConnectorCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[this.direction]).orElse(null);
			if (handler != null) {
				TileItemConduit	target				= null;
				boolean			currentCanExtract	= false;
				final int		startindx			= this.currentOutputIndex;

				while (currentCanExtract == false) {
					target = (TileItemConduit) grid.output.get(this.currentOutputIndex);
					currentCanExtract = TransferHelper.CanExtractFrom(handler, ItemStack.EMPTY, -1, (ItemFilter) this._connection[this.direction], target);

					if (!currentCanExtract)
						this.nextOutput();
					if (this.currentOutputIndex == startindx)
						break;
				}

				if (currentCanExtract) {
					extracted = TransferHelper.ExtractFrom(handler, ItemStack.EMPTY, -1, (ItemFilter) this._connection[this.direction], this._connection[this.direction].BANDWIDTH_UPGRADE ? 64 : this.TRANSFER_LIMIT, true, target);
					final ItemStack result = target.insertToAny(extracted.copy(), true);
					if (!result.isEmpty()) {
						extracted = TransferHelper.ExtractFrom(handler, result.copy(), -1, (ItemFilter) this._connection[this.direction], result.getCount(), false, target);
						target.insertToAny(extracted.copy(), false);
					}
				}
			}
		}
	}

	@Override
	public void uninstallGuiTab(GuiModuleComon guiModuleComon, Direction side) {
		this._connection[side.getIndex()].uninstallUpgrade(guiModuleComon.getModuleID(), this);
		this.setChanged();
		markBlockForUpdate(this.level, this.worldPosition);
		super.uninstallGuiTab(guiModuleComon, side);
	}

}
