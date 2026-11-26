package com.tomevoll.routerreborn.tileentity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.cablenetwork.WorldGridHandler;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.IInOutSideTile;
import com.tomevoll.routerreborn.gui.block.modules.ISideConfigTile;
import com.tomevoll.routerreborn.gui.block.modules.ISideFilterTile;
import com.tomevoll.routerreborn.gui.block.modules.ITileFilterTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleInOutSide;
import com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilter;
import com.tomevoll.routerreborn.gui.block.modules.ModuleMachineFilter;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstone;
import com.tomevoll.routerreborn.gui.block.modules.ModuleSideConfig;
import com.tomevoll.routerreborn.gui.block.modules.ModuleText;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.items.IUpgradable;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;
import com.tomevoll.routerreborn.util.CapabilityScanner;
import com.tomevoll.routerreborn.util.InfoTile;
import com.tomevoll.routerreborn.util.ItemFilter;
import com.tomevoll.routerreborn.util.TileFilter;
import com.tomevoll.routerreborn.util.TransferHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Router: moves items one by one between its single buffer slot and every inventory reachable through router
 * conduits (insert or extract mode), with optional upgrades.
 */
public class TileEntityRouter extends AbstractGuiTile implements TickableTile, IGuiRedstoneTile, ITileFilterTile, ISideConfigTile, ISideFilterTile, IInOutSideTile,
		IUpgradable, IItemHandler {

	int											CURRENT					= 0;
	/** Eject upgrade: per face {@link ISideConfigTile#NONE} or {@link ISideConfigTile#OUTPUT} (= eject there). */
	final int[]									EJECT_MODES				= new int[6];
	/** Eject upgrade: one filter per face; empty = eject everything. */
	final ItemFilter[]							EJECT_FILTERS			= new ItemFilter[6];
	boolean										EXTRACT					= false;
	private final LazyOptional<IItemHandler>	handler					= LazyOptional.of(() -> this);
	boolean										hasScanned				= false;
	boolean										isClogged				= false;
	ItemFilter									ITEM_FILTER				= new ItemFilter(true, true, true);
	boolean										lastRedstone			= false;
	ItemStack									lastStack				= ItemStack.EMPTY;
	int											lastTransferFail		= -1;
	List<InfoTile>								MACHINELIST				= new ArrayList<>();
	Class<?>[]									PASS_THREW				= { TileRouterConduit.class };
	List<InfoTile>								PASSTHREWLIST			= new ArrayList<>();
	TileFilter									MACHINE_FILTER			= new TileFilter(new ArrayList<>(), Arrays.asList(this.PASS_THREW), false);
	int											REDSTONE_MODE			= 0;
	@Nullable
	CapabilityScanner							SCANNER;
	private int									scanTimerWait;
	int											SELECTEDSLOT			= 0;
	int											SIDE					= 0;
	ItemStack									SLOT					= ItemStack.EMPTY;
	boolean										SLOTMODE				= false;
	boolean										UPGRADE_EJECT			= false;
	boolean										UPGRADE_ITEMFILTER		= false;
	boolean										UPGRADE_MACHINEFILTER	= false;
	boolean										UPGRADE_REDSTONE		= true;
	boolean										UPGRADE_SORT			= false;
	boolean										UPGRADE_SPEED			= false;
	boolean										UPGRADE_STACK			= false;

	public TileEntityRouter(BlockPos pos, BlockState state) {
		super(ModBlocks.TILE_ROUTER.get(), pos, state);
		for (int i = 0; i < 6; i++)
			this.EJECT_FILTERS[i] = new ItemFilter(false, false, true);
	}

	private boolean checkRedstone() {
		final boolean powered = this.isBlockIndirectlyGettingPowered(this.worldPosition) > 0;
		switch (this.REDSTONE_MODE) {
		case 1:
			return powered;
		case 2:
			return !powered;
		case 3:
			if (!this.lastRedstone && powered) {
				this.lastRedstone = true;
				return true;
			}
			this.lastRedstone = powered;
			return false;
		case 5:
			if (!this.lastRedstone && powered) {
				this.lastRedstone = true;
				this.doRescan(); // rescan on pulse
			}
			this.lastRedstone = powered;
			return true;
		default:
			return true;
		}
	}

	/** Item handler of a scanned machine; side null = slot mode (any side). */
	private static @Nullable IItemHandler itemHandler(InfoTile tile, @Nullable Direction side) {
		return tile.tile.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
	}

	private @Nullable Direction transferSide() {
		return this.SLOTMODE ? null : Direction.values()[this.SIDE];
	}

	private void dropAtRouter(ItemStack stack) {
		if (this.level != null && !stack.isEmpty())
			Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), stack);
	}

	/** Eject the buffer through every Output face whose filter accepts it (empty filter = everything). */
	private void doEject() {
		for (final Direction d : Direction.values()) {
			if (this.SLOT.isEmpty())
				return;
			if (this.EJECT_MODES[d.get3DDataValue()] != OUTPUT || !ISideFilterTile.accepts(this.EJECT_FILTERS[d.get3DDataValue()], this.SLOT))
				continue;
			final BlockEntity tile = this.level.getBlockEntity(this.worldPosition.relative(d));
			if (tile != null) {
				final IItemHandler hand = tile.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite()).orElse(null);
				if (hand != null)
					this.SLOT = ItemHandlerHelper.insertItemStacked(hand, this.SLOT, false);
			}
		}
	}

	@Override
	public void doRescan() {
		this.SCANNER = new CapabilityScanner();
		if (this.UPGRADE_MACHINEFILTER)
			this.SCANNER.scanForCapability(ForgeCapabilities.ITEM_HANDLER, this.level, this.worldPosition, 0, this.MACHINE_FILTER);
		else {
			final TileFilter filter = new TileFilter(new ArrayList<>(), Arrays.asList(this.PASS_THREW), true);
			this.SCANNER.scanForCapability(ForgeCapabilities.ITEM_HANDLER, this.level, this.worldPosition, 0, filter);
		}
	}

	@Override
	public void dropExtraItems() {
		if (this.ITEM_FILTER != null) {
			this.ITEM_FILTER.dropItems(this);
			if (this.UPGRADE_ITEMFILTER)
				this.dropAtRouter(new ItemStack(ModBlocks.ITEM_ITEMFILTER.get()));
		}
		if (this.UPGRADE_MACHINEFILTER)
			this.dropAtRouter(new ItemStack(ModBlocks.ITEM_MACHINEFILTER.get()));
		if (this.UPGRADE_SORT)
			this.dropAtRouter(new ItemStack(ModBlocks.ITEM_THOROUGH.get()));
		if (this.UPGRADE_SPEED)
			this.dropAtRouter(new ItemStack(ModBlocks.ITEM_SPEED.get()));
		if (this.UPGRADE_STACK)
			this.dropAtRouter(new ItemStack(ModBlocks.ITEM_BANDWIDTH.get()));
		if (this.UPGRADE_EJECT)
			this.dropAtRouter(new ItemStack(ModBlocks.ITEM_EJECT.get()));

		if (this.level != null)
			WorldGridHandler.unRegisterRouter(this.level, this);
	}

	// ---- IItemHandler (the buffer slot) ----------------------------------------------------------------------

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (this.SLOT.isEmpty())
			return ItemStack.EMPTY;
		final int max = Math.min(amount, this.SLOT.getCount());
		final ItemStack toRet = simulate ? this.SLOT.copy().split(max) : this.SLOT.split(max);
		if (!simulate && this.SLOT.isEmpty())
			this.setChanged();
		return toRet;
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (this.SLOT.isEmpty()) {
			if (!simulate) {
				this.SLOT = stack.copy();
				this.setChanged();
			}
			return ItemStack.EMPTY;
		} else if (ItemStack.isSameItemSameComponents(stack, this.SLOT)) {
			final int max = this.SLOT.getMaxStackSize() - this.SLOT.getCount();
			final int toTR = Math.min(max, stack.getCount());

			if (!simulate)
				this.SLOT.grow(toTR);
			final ItemStack ret = stack.copy();
			ret.setCount(stack.getCount() - toTR);
			return ret;
		}
		return stack;
	}

	@Override
	public int getSlotLimit(int slot) {
		return 64;
	}

	@Override
	public int getSlots() {
		return 1;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		if (slot == 0)
			return this.SLOT;
		else if (slot > 0 && slot < this.ITEM_FILTER.getSlotCount() + 1)
			return this.ITEM_FILTER.getSlot(slot - 1);
		return ItemStack.EMPTY;
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return false;
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
		if (capability == ForgeCapabilities.ITEM_HANDLER)
			return this.handler.cast();
		return super.getCapability(capability, facing);
	}

	// ---- GUI slots (IFakeInventory): 0 = buffer, 1..9 = item filter -------------------------------------------

	@Override
	public ItemStack decrStackSize(int index, int count, int side) {
		if (index == 0) {
			final ItemStack s = this.getInOutSlotStack();
			final ItemStack ret = s.split(count);
			this.setInOutSlotStack(s);
			this.setChanged();
			return ret;
		} else if (index > 0 && index < this.ITEM_FILTER.getSlotCount() + 1) {
			final ItemStack ret = this.ITEM_FILTER.getSlot(index - 1).split(count);
			this.setChanged();
			return ret;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public int getContainerSize(int side) {
		return 1;
	}

	@Override
	public ItemStack getItem(int index, int side) {
		return this.getStackInSlot(index);
	}

	@Override
	public ItemStack removeItemNoUpdate(int index, int side) {
		if (index == 0) {
			final ItemStack s = this.getInOutSlotStack().copy();
			this.setInOutSlotStack(ItemStack.EMPTY);
			return s;
		} else if (index > 0 && index < this.ITEM_FILTER.getSlotCount() + 1) {
			final ItemStack ret = this.ITEM_FILTER.getSlot(index - 1).copy();
			this.ITEM_FILTER.setSlot(index - 1, ItemStack.EMPTY);
			return ret;
		}
		this.setChanged();
		return ItemStack.EMPTY;
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
		if (index == 0)
			this.setInOutSlotStack(stack);
		else if (index > 0 && index < this.ITEM_FILTER.getSlotCount() + 1) {
			this.ITEM_FILTER.setSlot(index - 1, stack.copy());
			this.setChanged();
		}
	}

	@Override
	public void setChanged(int side) {
		this.setChanged();
	}

	@Override
	public int getGuiValueOf(int par, int side) {
		if (this.ITEM_FILTER == null)
			return 0;
		return switch (par) {
		case 1 -> this.ITEM_FILTER.redstoneMode;
		case 2 -> this.ITEM_FILTER.getUseMeta() ? 1 : 0;
		case 3 -> this.ITEM_FILTER.getUseOreDict() ? 1 : 0;
		case 4 -> this.ITEM_FILTER.getWhiteList() ? 1 : 0;
		default -> 0;
		};
	}

	@Override
	public void setValue(int id, int value, int side) {
		if (this.ITEM_FILTER == null)
			return;
		switch (id) {
		case 1 -> this.ITEM_FILTER.redstoneMode = value;
		case 2 -> this.ITEM_FILTER.setUseMeta(value == 1);
		case 3 -> this.ITEM_FILTER.setUseOreDict(value == 1);
		case 4 -> this.ITEM_FILTER.setWhiteList(value == 1);
		default -> {
		}
		}
		this.setChanged();
	}

	// ---- eject tab (ISideConfigTile None/Output + ISideFilterTile) / IInOutSideTile / IGuiRedstoneTile --------

	@Override
	public int getSideMode(Direction side) {
		return this.EJECT_MODES[side.get3DDataValue()];
	}

	@Override
	public void setSideMode(Direction side, int mode) {
		this.EJECT_MODES[side.get3DDataValue()] = mode == OUTPUT ? OUTPUT : NONE;
		this.setChanged();
	}

	/** Ejecting is always automatic (the tab hides the toggle). */
	@Override
	public boolean getSideAuto(Direction side) {
		return true;
	}

	@Override
	public void setSideAuto(Direction side, boolean value) {
	}

	@Override
	public BlockState getConfigBlockState() {
		return this.getBlockState();
	}

	@Override
	public ItemFilter getSideFilter(Direction face) {
		return this.EJECT_FILTERS[face.get3DDataValue()];
	}

	@Override
	public void onSideFilterChanged(Direction face) {
		this.setChanged();
	}

	@Override
	public int getInOutMode() {
		return this.EXTRACT ? 1 : 0;
	}

	@Override
	public void setInOutMode(int mode) {
		this.EXTRACT = mode == 1;
		this.setChanged();
	}

	@Override
	public int getInOutSide() {
		return this.SIDE;
	}

	@Override
	public void setInOutSide(int side) {
		this.SIDE = side;
		this.setChanged();
	}

	@Override
	public int getInOutSlot() {
		return this.SELECTEDSLOT;
	}

	@Override
	public void setInOutSlot(int s) {
		this.SELECTEDSLOT = s;
		this.setChanged();
	}

	@Override
	public ItemStack getInOutSlotStack() {
		if (this.SLOT == null)
			this.SLOT = ItemStack.EMPTY;
		return this.SLOT;
	}

	@Override
	public void setInOutSlotStack(ItemStack stack) {
		this.SLOT = stack;
	}

	@Override
	public boolean getIsSlotMode() {
		return this.SLOTMODE;
	}

	@Override
	public void setIsSlotMode(boolean slotMode) {
		this.SLOTMODE = slotMode;
		this.setChanged();
	}

	@Override
	public int getRedstoneMode(@Nullable Direction side) {
		return this.REDSTONE_MODE;
	}

	@Override
	public void setRedstoneMode(int mode, @Nullable Direction side) {
		this.REDSTONE_MODE = mode;
		this.setChanged();
	}

	@Override
	public void RegisterRedstoneModes(ModuleRedstone module, @Nullable Direction side) {
		module.AddRedstoneMode("Ignore", 0);
		module.AddRedstoneMode("Active High", 1);
		module.AddRedstoneMode("Active Low", 2);
		module.AddRedstoneMode("On Pulse", 3);
		// module.AddRedstoneMode("Emit When Clogged", 4);
		// module.AddRedstoneMode("Rescan on Pulse", 5);
	}

	// ---- ITileFilterTile -------------------------------------------------------------------------------------

	@Override
	public List<InfoTile> getUnfilteredList() {
		return new CapabilityScanner().scanForConnectedCapabilitySTA(ForgeCapabilities.ITEM_HANDLER, this.level, this.worldPosition, Arrays.asList(this.PASS_THREW));
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	// ---- GUI modules -----------------------------------------------------------------------------------------

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction dir, Player player) {
		modules.add(new ModuleInOutSide(new ItemStack(ModBlocks.BLOCK_ROUTER.get()), this, null));

		if (this.UPGRADE_MACHINEFILTER)
			modules.add(new ModuleMachineFilter(new ItemStack(ModBlocks.ITEM_MACHINEFILTER.get()), this, this.MACHINE_FILTER, null).setRemovable(true));

		if (this.UPGRADE_ITEMFILTER)
			modules.add(new ModuleItemFilter(new ItemStack(ModBlocks.ITEM_ITEMFILTER.get()), Direction.UP, false).setRemovable(true));

		if (this.UPGRADE_SPEED)
			modules.add(new ModuleText(new ItemStack(ModBlocks.ITEM_SPEED.get()),
					"Will increase speed by jumping to the next available machine that can accept the item, or can be extracted from", "speedupgrade", null).setRemovable(true));
		if (this.UPGRADE_STACK)
			modules.add(new ModuleText(new ItemStack(ModBlocks.ITEM_BANDWIDTH.get()), "Will transfer a stack at the time.", "stackupgrade", null).setRemovable(true));
		if (this.UPGRADE_SORT)
			modules.add(new ModuleText(new ItemStack(ModBlocks.ITEM_THOROUGH.get()), "Will fill one machine before moving on.\nCan be used to sort items into barrels.", "sortupgrade", null)
					.setRemovable(true));

		if (this.UPGRADE_EJECT)
			modules.add(new ModuleSideConfig("eject", new ItemStack(ModBlocks.ITEM_EJECT.get()), this, null, ModuleSideConfig.NONE_OR_OUTPUT, false).setRemovable(true));

		if (this.UPGRADE_REDSTONE)
			modules.add(new ModuleRedstone(this, null));
	}

	/** Uninstall button of an upgrade tab: drop the upgrade item and turn the upgrade off. */
	@Override
	public void removeModule(GuiModule module, @Nullable Direction side, Player player) {
		ItemStack toDrop = ItemStack.EMPTY;

		switch (module.getId()) {
		case "eject" -> {
			toDrop = new ItemStack(ModBlocks.ITEM_EJECT.get());
			this.UPGRADE_EJECT = false;
		}
		case "itemfilter" -> {
			toDrop = new ItemStack(ModBlocks.ITEM_ITEMFILTER.get());
			this.UPGRADE_ITEMFILTER = false;
			this.ITEM_FILTER.dropItems(this);
		}
		case "machinefilter" -> {
			toDrop = new ItemStack(ModBlocks.ITEM_MACHINEFILTER.get());
			this.UPGRADE_MACHINEFILTER = false;
		}
		case "speedupgrade" -> {
			toDrop = new ItemStack(ModBlocks.ITEM_SPEED.get());
			this.UPGRADE_SPEED = false;
		}
		case "stackupgrade" -> {
			toDrop = new ItemStack(ModBlocks.ITEM_BANDWIDTH.get());
			this.UPGRADE_STACK = false;
		}
		case "sortupgrade" -> {
			toDrop = new ItemStack(ModBlocks.ITEM_THOROUGH.get());
			this.UPGRADE_SORT = false;
		}
		default -> {
		}
		}

		this.dropAtRouter(toDrop);
		this.setChanged();
		this.syncToClients();
	}

	// ---- upgrades --------------------------------------------------------------------------------------------

	@Override
	public UPGRADEINSTALLSTATE onUpgradeUsed(Item item, @Nullable Direction side) {
		if (item == ModBlocks.ITEM_MACHINEFILTER.get()) {
			if (this.UPGRADE_MACHINEFILTER)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			this.UPGRADE_MACHINEFILTER = true;
			return this.upgradeInstalled();
		}
		if (item == ModBlocks.ITEM_ITEMFILTER.get()) {
			if (this.UPGRADE_ITEMFILTER)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			this.UPGRADE_ITEMFILTER = true;
			return this.upgradeInstalled();
		}
		if (item == ModBlocks.ITEM_EJECT.get()) {
			if (this.UPGRADE_EJECT)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			this.UPGRADE_EJECT = true;
			return this.upgradeInstalled();
		}
		if (item == ModBlocks.ITEM_SPEED.get()) {
			if (this.UPGRADE_SPEED)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			this.UPGRADE_SPEED = true;
			return this.upgradeInstalled();
		}
		if (item == ModBlocks.ITEM_BANDWIDTH.get()) {
			if (this.UPGRADE_STACK)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			this.UPGRADE_STACK = true;
			return this.upgradeInstalled();
		}
		if (item == ModBlocks.ITEM_THOROUGH.get()) {
			if (this.UPGRADE_SORT)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			this.UPGRADE_SORT = true;
			return this.upgradeInstalled();
		}
		return UPGRADEINSTALLSTATE.NOT_VALID;
	}

	private UPGRADEINSTALLSTATE upgradeInstalled() {
		this.setChanged();
		this.syncToClients();
		return UPGRADEINSTALLSTATE.INSTALL_OK;
	}

	// ---- lifecycle -------------------------------------------------------------------------------------------

	/** Sends the buffer to clients (router renderer) when its item type changes. */
	@Override
	public void setChanged() {
		super.setChanged();
		if (this.level != null && !this.level.isClientSide() && !this.lastEqualCurrent())
			this.syncToClients();
	}

	private boolean lastEqualCurrent() {
		if (this.lastStack.isEmpty() != this.SLOT.isEmpty() || this.lastStack.getItem() != this.SLOT.getItem()) {
			this.lastStack = this.SLOT.copy();
			return false;
		}
		return true;
	}

	@Override
	public void onLoad() {
		super.onLoad();
		if (this.level != null && !this.level.isClientSide())
			WorldGridHandler.registerRouter(this.level, this);
	}

	@Override
	public void onChunkUnloaded() {
		super.onChunkUnloaded();
		if (this.level != null && !this.level.isClientSide())
			WorldGridHandler.unRegisterRouter(this.level, this);
	}

	@Override
	public void setRemoved() {
		if (this.level != null && !this.level.isClientSide())
			WorldGridHandler.unRegisterRouter(this.level, this);
		super.setRemoved();
		this.handler.invalidate();
	}

	@Override
	public void TileNeighborChanged(BlockPos target, @Nullable BlockEntity t) {
		// rescans are triggered by the world break/place events instead
	}

	public void worldBreakBlockEvent(BlockPos pos) {
		for (final Direction dir : Direction.values())
			if (pos.equals(this.worldPosition.relative(dir))) {
				this.doRescan();
				return;
			}

		for (final InfoTile tile : this.PASSTHREWLIST)
			if (tile.pos.equals(pos)) {
				this.doRescan();
				return;
			}

		for (final InfoTile tile : this.MACHINELIST)
			if (tile.pos.equals(pos)) {
				this.doRescan();
				return;
			}
	}

	public void worldPlaceBlockEvent(BlockPos pos, BlockState placedBlock) {
		for (final Direction dir : Direction.values())
			if (pos.equals(this.worldPosition.relative(dir))) {
				this.doRescan();
				return;
			}

		for (final InfoTile tile : this.PASSTHREWLIST)
			for (final Direction dir : Direction.values())
				if (tile.pos.equals(pos.relative(dir))) {
					this.doRescan();
					return;
				}

		for (final InfoTile tile : this.MACHINELIST)
			for (final Direction dir : Direction.values())
				if (tile.pos.equals(pos.relative(dir))) {
					this.doRescan();
					return;
				}
	}

	// ---- tick ------------------------------------------------------------------------------------------------

	@Override
	public void tick() {
		if (this.level != null && !this.level.isClientSide())
			this.tickServer();
	}

	private void tickServer() {
		if (this.level.getGameTime() % 40 == 0)
			this.syncToClients();

		if (this.scanTimerWait > 0) {
			this.scanTimerWait--;
			if (this.scanTimerWait == 1) {
				this.doRescan();
				this.scanTimerWait = 0;
			} else
				return;
		}

		if (this.SCANNER != null) {
			if (!this.SCANNER.isDone())
				this.SCANNER.Tick();
			if (this.SCANNER.isDone()) {
				this.MACHINELIST = this.SCANNER.getObject();
				this.PASSTHREWLIST = this.SCANNER.getPassthrews();
				this.SCANNER.clear();
				this.SCANNER = null;
			}
		}

		// Auto rescan on world load or first placement
		if (this.level.getGameTime() % (this.isClogged ? 40 : 5) != 0)
			return;

		if (!this.hasScanned) {
			this.doRescan();
			this.hasScanned = true;
			return;
		}

		if (!this.checkRedstone())
			return;

		if (this.UPGRADE_EJECT && this.EXTRACT)
			this.doEject();

		if (this.MACHINELIST.isEmpty())
			return;

		if (this.CURRENT >= this.MACHINELIST.size())
			this.CURRENT = 0;

		if (this.SLOT.isEmpty() && this.isClogged)
			this.isClogged = false;

		if (!this.EXTRACT && this.SLOT.isEmpty())
			return;

		final InfoTile iTile = this.MACHINELIST.get(this.CURRENT);

		if (iTile.tile.isRemoved()) {
			this.scanTimerWait = 5;
			this.CURRENT = 0;
			return;
		}

		final ItemStack before = this.SLOT.copy();
		final boolean didTransfer = this.EXTRACT ? this.updateExtract(iTile) : this.UpdateOutput(iTile);

		if (didTransfer)
			this.lastTransferFail = -1;

		// Handle overflow eject
		if (!didTransfer && !this.EXTRACT)
			if (this.lastTransferFail == -1) {
				this.lastTransferFail = this.CURRENT;
				if (this.UPGRADE_SPEED && this.UPGRADE_EJECT) {
					this.lastTransferFail = -1;
					this.doEject();
				}
			} else if (this.lastTransferFail == this.CURRENT) {
				if (this.UPGRADE_EJECT)
					this.doEject();
				this.isClogged = true;
			}

		if (didTransfer && this.isClogged)
			this.isClogged = false;

		if (!this.UPGRADE_SORT || !didTransfer)
			this.CURRENT++;

		// the buffer changed: save it (and sync the renderer if the item type changed)
		if (!ItemStack.matches(before, this.SLOT))
			this.setChanged();
	}

	boolean updateExtract(InfoTile tile) {
		final int slot = this.SLOTMODE ? this.SELECTEDSLOT : -1;
		final ItemFilter filter = this.UPGRADE_ITEMFILTER ? this.ITEM_FILTER : null;
		final int max = this.UPGRADE_STACK ? 64 : 1;

		IItemHandler handler = itemHandler(tile, this.transferSide());
		if (handler == null) {
			this.hasScanned = false; // apparently need a rescan
			return false;
		}

		if (!TransferHelper.CanExtractFrom(handler, this.SLOT, slot, filter)) {
			if (!this.UPGRADE_SPEED)
				return false;
			final int r = TransferHelper.GetFirstCanExtractFrom(this.MACHINELIST, this.SLOT, slot, this.transferSide(), filter, this.CURRENT);
			if (r == -1)
				return false;
			this.CURRENT = r;
			handler = itemHandler(this.MACHINELIST.get(this.CURRENT), this.transferSide());
		}

		final ItemStack extracted = TransferHelper.ExtractFrom(handler, this.SLOT, slot, filter, max, false);
		if (extracted.isEmpty())
			return false;
		if (!this.SLOT.isEmpty())
			this.SLOT.grow(extracted.getCount());
		else
			this.SLOT = extracted.copy();
		return true;
	}

	boolean UpdateOutput(InfoTile iTile) {
		// No point looping through machines if the item doesn't pass the filter
		if (this.UPGRADE_ITEMFILTER && !this.ITEM_FILTER.checkFilter(this.SLOT))
			return false;

		final Direction side = this.transferSide();
		IItemHandler handler;

		if (this.UPGRADE_SORT && this.UPGRADE_SPEED) {
			// SORTING and SPEED: jump to the first machine that already has the item and can accept more
			if (!this.SLOTMODE) {
				if (!TransferHelper.HasTypeAndCanAcceptStack(iTile, side, this.SLOT)) {
					final int r = TransferHelper.GetFirstHasAndCanAcceptStack(this.MACHINELIST, this.SLOT, side);
					if (r > -1)
						this.CURRENT = r;
				}
			} else if (!TransferHelper.SlotHasTypeAndCanAcceptStack(iTile, null, this.SLOT, this.SELECTEDSLOT)) {
				final int r = TransferHelper.GetFirstSlotHasAndCanAcceptStack(this.MACHINELIST, this.SLOT, this.SELECTEDSLOT);
				if (r > -1)
					this.CURRENT = r;
			}
			handler = itemHandler(this.MACHINELIST.get(this.CURRENT), side);
		} else if (!this.UPGRADE_SORT && this.UPGRADE_SPEED) {
			// SPEED only: jump to the next machine that can accept the item
			final int r = !this.SLOTMODE ? TransferHelper.GetFirstCanAcceptStack(this.MACHINELIST, this.SLOT, side, this.CURRENT)
					: TransferHelper.GetFirstSlotCanAcceptStack(this.MACHINELIST, this.SLOT, this.SELECTEDSLOT, this.CURRENT);
			if (r != this.CURRENT && r > -1)
				this.CURRENT = r;
			handler = itemHandler(this.MACHINELIST.get(this.CURRENT), side);
		} else if (this.UPGRADE_SORT) {
			// SORTING only: wait until the round robin reaches the first machine that already has the item
			final int r = !this.SLOTMODE ? TransferHelper.GetFirstHasAndCanAcceptStack(this.MACHINELIST, this.SLOT, side)
					: TransferHelper.GetFirstSlotHasAndCanAcceptStack(this.MACHINELIST, this.SLOT, this.SELECTEDSLOT);
			if (r > -1 && r != this.CURRENT)
				return false;
			handler = itemHandler(iTile, side);
		} else
			handler = itemHandler(iTile, side);

		if (handler == null)
			return false;

		final int max = this.UPGRADE_STACK ? 64 : 1;
		final ItemStack ret = !this.SLOTMODE ? TransferHelper.insertStackToAny(handler, this.SLOT, max, false)
				: TransferHelper.insertStackToSlot(handler, this.SLOT, max, this.SELECTEDSLOT);

		final boolean didTransfer = ret.getCount() != this.SLOT.getCount();
		this.SLOT = ret;
		return didTransfer;
	}

	// ---- save / load -----------------------------------------------------------------------------------------

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		this.MACHINE_FILTER.load(in);
		this.ITEM_FILTER.load(in);
		final int[] ejectModes = in.getIntArray("ejectModes").orElse(null);
		final int oldEjectSide = in.getIntOr("ejectside", -1); // saves from before multiple eject sides
		for (int i = 0; i < 6; i++) {
			this.EJECT_MODES[i] = ejectModes != null && ejectModes.length == 6 ? ejectModes[i] == OUTPUT ? OUTPUT : NONE : i == oldEjectSide ? OUTPUT : NONE;
			this.EJECT_FILTERS[i] = new ItemFilter(false, false, true);
			final ItemFilter f = this.EJECT_FILTERS[i];
			in.child("ejectFilter" + i).ifPresent(f::load);
		}
		this.REDSTONE_MODE = in.getIntOr("redstonemode", 0);
		this.EXTRACT = in.getBooleanOr("extract", false);
		this.SLOTMODE = in.getBooleanOr("slotmode", false);
		this.SIDE = in.getIntOr("side", 0);
		this.SELECTEDSLOT = in.getIntOr("selectedslot", 0);
		this.SLOT = in.read("slotstack", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);

		this.UPGRADE_SPEED = in.getBooleanOr("upgrade_speed", false);
		this.UPGRADE_STACK = in.getBooleanOr("upgrade_stack", false);
		this.UPGRADE_REDSTONE = in.getBooleanOr("upgrade_redstone", true);
		this.UPGRADE_ITEMFILTER = in.getBooleanOr("upgrade_itemfilter", false);
		this.UPGRADE_MACHINEFILTER = in.getBooleanOr("upgrade_machinefilter", false);
		this.UPGRADE_SORT = in.getBooleanOr("upgrade_sort", false);
		this.UPGRADE_EJECT = in.getBooleanOr("upgrade_eject", false);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		this.MACHINE_FILTER.save(out);
		this.ITEM_FILTER.save(out);
		out.putIntArray("ejectModes", this.EJECT_MODES.clone());
		for (int i = 0; i < 6; i++)
			this.EJECT_FILTERS[i].save(out.child("ejectFilter" + i));
		out.putInt("redstonemode", this.REDSTONE_MODE);
		out.putBoolean("extract", this.EXTRACT);
		out.putBoolean("slotmode", this.SLOTMODE);
		out.putInt("side", this.SIDE);
		out.putInt("selectedslot", this.SELECTEDSLOT);
		out.store("slotstack", ItemStack.OPTIONAL_CODEC, this.SLOT);

		out.putBoolean("upgrade_speed", this.UPGRADE_SPEED);
		out.putBoolean("upgrade_stack", this.UPGRADE_STACK);
		out.putBoolean("upgrade_redstone", this.UPGRADE_REDSTONE);
		out.putBoolean("upgrade_itemfilter", this.UPGRADE_ITEMFILTER);
		out.putBoolean("upgrade_machinefilter", this.UPGRADE_MACHINEFILTER);
		out.putBoolean("upgrade_sort", this.UPGRADE_SORT);
		out.putBoolean("upgrade_eject", this.UPGRADE_EJECT);
	}
}
