package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.cablenetwork.WorldGridHandler;
import com.tomevoll.routerreborn.gui.block.GuiModuleComon;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.IEjectTile;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.IInOutSideTile;
import com.tomevoll.routerreborn.gui.block.modules.ITileFilterTile;
import com.tomevoll.routerreborn.gui.block.modules.InOutSideClientModule;
import com.tomevoll.routerreborn.gui.block.modules.InOutSideServerModule;
import com.tomevoll.routerreborn.gui.block.modules.ModuleEjectClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleEjectServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilterClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilterServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleMachineFilterClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleMachineFilterServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleTextClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleTextServer;
import com.tomevoll.routerreborn.items.IUpgradable;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;
import com.tomevoll.routerreborn.util.CapabilityScanner;
import com.tomevoll.routerreborn.util.InfoTile;
import com.tomevoll.routerreborn.util.ItemFilter;
import com.tomevoll.routerreborn.util.TileFilter;
import com.tomevoll.routerreborn.util.TransferHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class TileEntityRouter extends AbstractGuiTile implements TickableTile, IGuiRedstoneTile, ITileFilterTile, IEjectTile, IInOutSideTile, IUpgradable, IItemHandler {

	public static void markBlockForUpdate(Level world, BlockPos pos) {
		if (world.isClientSide)
			return;

		world.markAndNotifyBlock(pos, world.getChunkAt(pos), world.getBlockState(pos), world.getBlockState(pos), 3, 0);
		// ((ServerWorld) world).blockEntityChanged(pos, null);
	}

	public static void RouterUpdateClients(TileEntityRouter tile, BlockPos pos, Level world) {
		final int						x			= pos.getX();
		final int						y			= pos.getY();
		final int						z			= pos.getZ();

		final int						range		= 120;
		final List<ServerPlayer>	list		= world.getEntitiesOfClass(ServerPlayer.class, new AABB(x - range, y - range, z - range, x + range, y + range, z + range));
		final CompoundTag				syncData	= new CompoundTag();
		tile.writeSyncToNBT(syncData);

		for (final ServerPlayer player : list)
			player.connection.sendPacket(new ClientboundBlockEntityDataPacket(pos, 0, syncData));
	}

	int											CURRENT					= 0;
	int											delayUpdate				= 20;
	int											EJECT_SIDE				= -1;
	boolean										EXTRACT					= false;
	private final LazyOptional<IItemHandler>	handler					= LazyOptional.of(() -> this);
	boolean										hasScanned				= false;
	boolean										isClogged				= false;
	ItemFilter									ITEM_FILTER				= new ItemFilter(true, true, true);
	boolean										lastRedstone			= false;
	ItemStack									lastStack				= ItemStack.EMPTY;
	int											lastTransferFail		= -1;
	List<InfoTile>								MACHINELIST				= new ArrayList<InfoTile>();
	Class<?>[]									PASS_THREW				= { TileRouterConduit.class };
	List<InfoTile>								PASSTHREWLIST			= new ArrayList<InfoTile>();
	TileFilter									MACHINE_FILTER			= new TileFilter(new ArrayList<String>(), Arrays.asList(this.PASS_THREW), false);
	int											REDSTONE_MODE			= 0;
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

	public TileEntityRouter() {
		super(ModBlocks.TILE_ROUTER);
	}

	private boolean checkRedstone() {
		switch (this.REDSTONE_MODE) {
		case 1:
			return this.isBlockIndirectlyGettingPowered(this.worldPosition) > 0;
		case 2:
			return this.isBlockIndirectlyGettingPowered(this.worldPosition) <= 0;
		case 3:
			if (!this.lastRedstone && this.isBlockIndirectlyGettingPowered(this.worldPosition) > 0) {
				this.lastRedstone = true;
				return true;
			}
			this.lastRedstone = this.isBlockIndirectlyGettingPowered(this.worldPosition) > 0;
			return false;
		case 5:
			if (!this.lastRedstone && this.isBlockIndirectlyGettingPowered(this.worldPosition) > 0) {
				this.lastRedstone = true;
				this.doRescan(); // rescan on pulse
			}
			this.lastRedstone = this.isBlockIndirectlyGettingPowered(this.worldPosition) > 0;
			return true;

		default:
			return true;
		}
	}

	@Override
	public ItemStack decrStackSize(int index, int count, int side) {
		if (index == 0) {
			final ItemStack	s	= this.getInOutSlotStack();
			final ItemStack	ret	= s.split(count);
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

	private void doEject() {

		if (this.EJECT_SIDE > -1) {
			final BlockEntity tile = this.level.getBlockEntity(this.worldPosition.add(Direction.values()[this.EJECT_SIDE].getNormal()));
			if (tile != null && tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[this.EJECT_SIDE].getOpposite()).isPresent()) {
				final IItemHandler hand = tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[this.EJECT_SIDE].getOpposite()).resolve().get();
				this.SLOT = ItemHandlerHelper.insertItemStacked(hand, this.SLOT, false);
			}
		}

	}

	@Override
	public void doRescan() {
		this.SCANNER = new CapabilityScanner();
		if (this.UPGRADE_MACHINEFILTER)
			this.SCANNER.scanForCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, this.level, this.worldPosition, 0, this.MACHINE_FILTER);
		else {
			final TileFilter filter = new TileFilter(new ArrayList<String>(), Arrays.asList(this.PASS_THREW), true);
			this.SCANNER.scanForCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, this.getLevel(), this.getPos(), 0, filter);
		}

	}

	@Override
	public void dropExtraItems() {
		if (this.ITEM_FILTER != null) {
			this.ITEM_FILTER.dropContents(this);
			if (this.UPGRADE_ITEMFILTER)
				Containers.dropItemStack(this.getLevel(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ(), new ItemStack(ModBlocks.ITEM_ITEMFILTER));
		}

		if (this.UPGRADE_MACHINEFILTER)
			Containers.dropItemStack(this.getLevel(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ(), new ItemStack(ModBlocks.ITEM_MACHINEFILTER));

		if (this.UPGRADE_SORT)
			Containers.dropItemStack(this.getLevel(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ(), new ItemStack(ModBlocks.ITEM_THOROUGH));

		if (this.UPGRADE_SPEED)
			Containers.dropItemStack(this.getLevel(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ(), new ItemStack(ModBlocks.ITEM_SPEED));

		if (this.UPGRADE_STACK)
			Containers.dropItemStack(this.getLevel(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ(), new ItemStack(ModBlocks.ITEM_BANDWIDTH));

		if (this.UPGRADE_EJECT)
			Containers.dropItemStack(this.getLevel(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ(), new ItemStack(ModBlocks.ITEM_EJECT));

		WorldGridHandler.unRegisterRouter(this.level, this);

	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		final int	max		= Math.min(amount, this.SLOT.getCount());
		ItemStack	toRet	= ItemStack.EMPTY;

		if (this.SLOT.isEmpty())
			toRet = ItemStack.EMPTY;
		else if (!simulate)
			toRet = this.SLOT.split(max);
		else
			toRet = this.SLOT.copy().split(max);
		if (!simulate && this.SLOT.isEmpty())
			this.setChanged();
		return toRet;

	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction facing) {

		if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
			return (LazyOptional<T>) this.handler;
		return super.getCapability(capability, facing);
	}

	@Override
	public Direction getEjectVal() {
		return this.EJECT_SIDE == -1 ? null : Direction.values()[this.EJECT_SIDE];
	}

	@Override
	public int getGuiValueOf(int par, int side) {
		if (this.ITEM_FILTER == null)
			return 0;
		switch (par) {

		case 1:
			return this.ITEM_FILTER.redstoneMode;
		case 2:
			return this.ITEM_FILTER.getUseMeta() ? 1 : 0;
		case 3:
			return this.ITEM_FILTER.getUseOreDict() ? 1 : 0;
		case 4:
			return this.ITEM_FILTER.getWhiteList() ? 1 : 0;

		}

		return 0;
	}

	@Override
	public int getInOutMode() {
		return this.EXTRACT ? 1 : 0;
	}

	@Override
	public int getInOutSide() {
		return this.SIDE;
	}

	@Override
	public int getInOutSlot() {
		return this.SELECTEDSLOT;
	}

	@Override
	public ItemStack getInOutSlotStack() {
		if (this.SLOT == null)
			this.SLOT = ItemStack.EMPTY;
		return this.SLOT;
	}

	@Override
	public boolean getIsSlotMode() {
		return this.SLOTMODE;
	}

	@Override
	public int getRedstoneMode(Direction side) {
		return this.REDSTONE_MODE;
	}

	@Override
	public int getContainerSize(int side) {
		return 1;// UPGRADE_ITEMFILTER ? 9 : 1;
	}

	@Override
	public int getSlotLimit(int slot) {
		return 64;
	}

	// @Override public int getRedstoneOutput() { return isClogged ? 15 : 0; }

	// @Override public boolean canProvideRedstone() { return REDSTONE_MODE == 4; }

	@Override
	public int getSlots() {
		return 1;
	}

	@Override
	public ItemStack getItem(int slot) {
		if (slot == 0)
			return this.SLOT;
		else if (slot > 0 && slot < this.ITEM_FILTER.getSlotCount() + 1)
			return this.ITEM_FILTER.getSlot(slot - 1);
		else
			return ItemStack.EMPTY;

	}

	@Override
	public ItemStack getItem(int index, int side) {
		if (index == 0)
			return this.getInOutSlotStack();
		else if (index > 0 && index < this.ITEM_FILTER.getSlotCount() + 1)
			return this.ITEM_FILTER.getSlot(index - 1);

		return ItemStack.EMPTY;
	}

	@Override
	public List<InfoTile> getUnfilteredList() {
		this.SCANNER = new CapabilityScanner();
		final List<InfoTile> lst = this.SCANNER.scanForConnectedCapabilitySTA(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, this.level, this.worldPosition, Arrays.asList(this.PASS_THREW));
		this.SCANNER = null;
		return lst;

	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {

		if (this.SLOT.isEmpty()) {
			if (!simulate) {
				this.SLOT = stack.copy();
				this.setChanged();
			}

			return ItemStack.EMPTY;
		} else if (ItemStack.isSame(stack, this.SLOT)) {
			final int	max		= this.SLOT.getMaxStackSize() - this.SLOT.getCount();
			final int	toTR	= Math.min(max, stack.getCount());

			if (!simulate)
				this.SLOT.grow(toTR);
			final ItemStack ret = stack.copy();
			ret.setCount(stack.getCount() - toTR);
			return ret;
		}

		return stack;
	}

	@Override
	public boolean mayPlace(int slot, ItemStack stack) {
		return false;
	}

	private boolean lastEqualCurrent() {
		if (((this.lastStack.isEmpty() && !this.SLOT.isEmpty()) || (this.SLOT.isEmpty() && !this.lastStack.isEmpty()))) {
			// RouterUpdateClients(this,pos,world);
			this.lastStack = this.SLOT.copy();
			this.delayUpdate = 20;
			return false;
		} else if (this.lastStack.getItem() != null && this.SLOT.getItem() != null && this.lastStack.getItem() != this.SLOT.getItem()) {
			// RouterUpdateClients(this,pos,world);
			this.lastStack = this.SLOT.copy();
			this.delayUpdate = 20;
			return false;
		}
		return true;
	}

	@Override
	public void setChanged() {
		super.setChanged();
		if (this.hasLevel() && !this.level.isClientSide && !this.lastEqualCurrent())
			RouterUpdateClients(this, this.worldPosition, this.level);
	}

	@Override
	public void setChanged(int side) {
		// super.setChanged(side);
		this.setChanged();
	}

	@Override
	public void unload() {
		super.unload();
		if (!this.level.isClientSide)
			WorldGridHandler.unRegisterRouter(this.level, this);
	}

	@Override
	public void onLoad() {
		super.onLoad();
		if (!this.level.isClientSide)
			WorldGridHandler.registerRouter(this.level, this);
	}

	@Override
	public UPGRADEINSTALLSTATE onUpgradeUsed(Item item, Direction side) {

		if (item.equals(ModBlocks.ITEM_MACHINEFILTER))
			if (this.UPGRADE_MACHINEFILTER)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			else {
				this.UPGRADE_MACHINEFILTER = true;

				return this.UpgradeInstalled();
			}

		if (item.equals(ModBlocks.ITEM_ITEMFILTER))
			if (this.UPGRADE_ITEMFILTER)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			else {
				this.UPGRADE_ITEMFILTER = true;

				return this.UpgradeInstalled();
			}

		if (item.equals(ModBlocks.ITEM_EJECT))
			if (this.UPGRADE_EJECT)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			else {
				this.UPGRADE_EJECT = true;

				return this.UpgradeInstalled();
			}

		if (item.equals(ModBlocks.ITEM_SPEED))
			if (this.UPGRADE_SPEED)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			else {
				this.UPGRADE_SPEED = true;

				return this.UpgradeInstalled();
			}
		if (item.equals(ModBlocks.ITEM_BANDWIDTH))
			if (this.UPGRADE_STACK)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			else {
				this.UPGRADE_STACK = true;

				return this.UpgradeInstalled();

			}
		if (item.equals(ModBlocks.ITEM_THOROUGH))
			if (this.UPGRADE_SORT)
				return UPGRADEINSTALLSTATE.INSTALL_ALREADY_INSTALLED;
			else {
				this.UPGRADE_SORT = true;

				return this.UpgradeInstalled();
			}

		return UPGRADEINSTALLSTATE.NOT_VALID;
	}

	@Override
	public void read(BlockState state, CompoundTag tagCompound) {
		super.read(state, tagCompound);
		this.MACHINE_FILTER.readFromNBT(tagCompound);
		this.ITEM_FILTER.readFromNBT(tagCompound);
		this.EJECT_SIDE = tagCompound.getInt("ejectside");
		this.REDSTONE_MODE = tagCompound.getInt("redstonemode");
		this.EXTRACT = tagCompound.getBoolean("extract");
		this.SLOTMODE = tagCompound.getBoolean("slotmode");
		this.SIDE = tagCompound.getInt("side");
		this.SELECTEDSLOT = tagCompound.getInt("selectedslot");

		this.SLOT = ItemStack.read(tagCompound.getCompound("slotstack"));
		if (this.SLOT == null)
			this.SLOT = ItemStack.EMPTY;

		this.UPGRADE_SPEED = tagCompound.getBoolean("upgrade_speed");
		this.UPGRADE_STACK = tagCompound.getBoolean("upgrade_stack");
		this.UPGRADE_REDSTONE = tagCompound.getBoolean("upgrade_redstone");
		this.UPGRADE_ITEMFILTER = tagCompound.getBoolean("upgrade_itemfilter");
		this.UPGRADE_MACHINEFILTER = tagCompound.getBoolean("upgrade_machinefilter");
		this.UPGRADE_SORT = tagCompound.getBoolean("upgrade_sort");
		this.UPGRADE_EJECT = tagCompound.getBoolean("upgrade_eject");

	}

	@Override
	public void readSyncFromNBT(CompoundTag tagCompound) {

		super.readSyncFromNBT(tagCompound);
		this.SLOT = ItemStack.read(tagCompound.getCompound("slotstack"));
		if (this.SLOT == null)
			this.SLOT = ItemStack.EMPTY;

		this.MACHINE_FILTER.readFromNBT(tagCompound);
		this.ITEM_FILTER.readFromNBT(tagCompound);

		this.UPGRADE_SPEED = tagCompound.getBoolean("upgrade_speed");
		this.UPGRADE_STACK = tagCompound.getBoolean("upgrade_stack");
		this.UPGRADE_REDSTONE = tagCompound.getBoolean("upgrade_redstone");
		this.UPGRADE_ITEMFILTER = tagCompound.getBoolean("upgrade_itemfilter");
		this.UPGRADE_MACHINEFILTER = tagCompound.getBoolean("upgrade_machinefilter");
		this.UPGRADE_SORT = tagCompound.getBoolean("upgrade_sort");
		this.UPGRADE_EJECT = tagCompound.getBoolean("upgrade_eject");

	}

	@Override
	public void registerClientModules(GuiContainerBase registry, Direction dir) {
		registry.registerModule(new InOutSideClientModule(new ItemStack(ModBlocks.BLOCK_ROUTER), this, null).setCanUninstall(false));

		if (this.UPGRADE_MACHINEFILTER)
			registry.registerModule(new ModuleMachineFilterClient(new ItemStack(ModBlocks.ITEM_MACHINEFILTER), null).setCanUninstall(true));

		if (this.UPGRADE_ITEMFILTER)
			registry.registerModule(new ModuleItemFilterClient(new ItemStack(ModBlocks.ITEM_ITEMFILTER), Direction.UP, false).setCanUninstall(true));

		if (this.UPGRADE_SPEED)
			registry.registerModule(new ModuleTextClient(new ItemStack(ModBlocks.ITEM_SPEED), "Will increase speed by jumping to the next available machine that can accept the item, or can be extracted from", "speedupgrade", null)
					.setCanUninstall(true));
		if (this.UPGRADE_STACK)
			registry.registerModule(new ModuleTextClient(new ItemStack(ModBlocks.ITEM_BANDWIDTH), "Will transfer a stack at the time.", "stackupgrade", null).setCanUninstall(true));
		if (this.UPGRADE_SORT)
			registry.registerModule(new ModuleTextClient(new ItemStack(ModBlocks.ITEM_THOROUGH), "Will fill one machine before moving on.\nCan be used to sort items into barrels.", "sortupgrade", null).setCanUninstall(true));

		if (this.UPGRADE_EJECT)
			registry.registerModule(new ModuleEjectClient(new ItemStack(ModBlocks.ITEM_EJECT), this, null).setCanUninstall(true));

		if (this.UPGRADE_REDSTONE)
			registry.registerModule(new ModuleRedstoneClient(this, null));

	}

	@Override
	public void RegisterRedstoneModes(ModuleRedstoneClient handler, Direction side) {
		handler.AddRedstoneMode("Ignore", 0);
		handler.AddRedstoneMode("Active High", 1);
		handler.AddRedstoneMode("Active Low", 2);
		handler.AddRedstoneMode("On Pulse", 3);
		// handler.AddRedstoneMode("Emit When Clogged", 4);
		// handler.AddRedstoneMode("Rescan on Pulse", 5);
	}

	@Override
	public void registerServerModules(GuiContainerBase registry, Direction dir) {
		registry.registerModule(new InOutSideServerModule(this, null));

		if (this.UPGRADE_MACHINEFILTER)
			registry.registerModule(new ModuleMachineFilterServer(this, this.MACHINE_FILTER, null));

		if (this.UPGRADE_ITEMFILTER)
			registry.registerModule(new ModuleItemFilterServer(Direction.UP, false));

		if (this.UPGRADE_SPEED)
			registry.registerModule(new ModuleTextServer("speedupgrade", null));
		if (this.UPGRADE_STACK)
			registry.registerModule(new ModuleTextServer("stackupgrade", null));
		if (this.UPGRADE_SORT)
			registry.registerModule(new ModuleTextServer("sortupgrade", null));

		if (this.UPGRADE_EJECT)
			registry.registerModule(new ModuleEjectServer(this, null));

		if (this.UPGRADE_REDSTONE)
			registry.registerModule(new ModuleRedstoneServer(this, null));

	}

	@Override
	public void remove() {
		if (!this.level.isClientSide)
			WorldGridHandler.unRegisterRouter(this.level, this);
		super.remove();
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
	public void setEjectValue(Direction val) {
		if (val == null)
			this.EJECT_SIDE = -1;
		else
			this.EJECT_SIDE = val.getIndex();

		this.setChanged();
	}

	@Override
	public void setInOutMode(int mode) {
		this.EXTRACT = mode == 1;
	}

	@Override
	public void setInOutSide(int side) {
		this.SIDE = side;
	}

	@Override
	public void setInOutSlot(int s) {
		this.SELECTEDSLOT = s;
	}

	@Override
	public void setInOutSlotStack(ItemStack stack) {
		this.SLOT = stack;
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
	public void setIsSlotMode(boolean slotMode) {
		this.SLOTMODE = slotMode;
	}

	@Override
	public void setRedstoneMode(int mode, Direction side) {
		this.REDSTONE_MODE = mode;
		this.setChanged();
	}

	@Override
	public void setValue(int id, int value, int side) {
		if (this.ITEM_FILTER == null)
			return;

		switch (id) {

		case 1:
			this.ITEM_FILTER.redstoneMode = value;
			break;
		case 2:
			this.ITEM_FILTER.setUseMeta(value == 1);
			break;
		case 3:
			this.ITEM_FILTER.setUseOreDict(value == 1);
			break;
		case 4:
			this.ITEM_FILTER.setWhiteList(value == 1);
			break;

		}
		this.setChanged();
	}

	@Override
	public void tick() {

		if (this.level.isClientSide)
			this.tickClient();
		else
			this.tickServer();
	}

	private void tickClient() {

	}

	private void tickServer() {

		/*
		 * delayUpdate--; if(delayUpdate < 0) delayUpdate = 0;
		 * 
		 */

		if (this.level.getLevelData().getGameTime() % 40 == 0)
			// world.mar
			// RouterUpdateClients(this,getPos(),world);
			// this.setChanged();
			this.level.markAndNotifyBlock(this.getPos(), this.level.getChunkAt(this.getPos()), this.level.getBlockState(this.getPos()), this.level.getBlockState(this.getPos()), 3, 0);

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
			// check if done now

			if (this.SCANNER.isDone()) {
				this.MACHINELIST = this.SCANNER.getObject();
				this.PASSTHREWLIST = this.SCANNER.getPassthrews();
				this.SCANNER.clear();
				this.SCANNER = null;
			}
		}

		// Auto rescan on world load or first placement
		if (this.level.getLevelData().getGameTime() % (this.isClogged ? 40 : 5) == 0) {
			if (!this.hasScanned) {
				this.doRescan();
				this.hasScanned = true;
				return;
			}

			if (!this.checkRedstone())
				return;

			if (this.UPGRADE_EJECT)
				if (this.EXTRACT)
					this.doEject();

			/*
			 * if(MACHINELIST.isEmpty() && SCANNER == null) { doRescan(); return; }
			 */
			if (!this.MACHINELIST.isEmpty()) {
				if (this.CURRENT >= this.MACHINELIST.size())
					this.CURRENT = 0;

				if (this.SLOT.isEmpty())
					if (this.isClogged)
						this.isClogged = false;
				// world.updateNeighborsAtExceptFromFacing(pos, this.getBlockState().getBlock(), null);
				// BlockUtil.markBlockForUpdate(world, pos);

				if (!this.EXTRACT && this.SLOT.isEmpty())
					return;

				final InfoTile iTile = this.MACHINELIST.get(this.CURRENT);

				if (iTile.tile.isRemoved()) {
					// doRescan();
					this.scanTimerWait = 5;
					this.CURRENT = 0;
					return;
				}

				boolean didTransfer = false;

				if (!this.EXTRACT)
					didTransfer = this.UpdateOutput(iTile);
				else
					didTransfer = this.updateExtract(iTile);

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
						// world.updateNeighborsAtExceptFromFacing(pos, this.getBlockState().getBlock(), null);
						// BlockUtil.markBlockForUpdate(world, pos);
					}

				if (didTransfer)
					if (this.isClogged)
						this.isClogged = false;
				// world.updateNeighborsAtExceptFromFacing(pos, this.getBlockState().getBlock(), null);
				// BlockUtil.markBlockForUpdate(world, pos);

				if (!this.UPGRADE_SORT || (this.UPGRADE_SORT && !didTransfer))
					this.CURRENT++;
			}
		}
	}

	@Override
	public void TileNeighborChanged(BlockPos target, BlockEntity t) {
		// if (!world.isClientSide)
		// doRescan();
	}

	@Override
	public void uninstallGuiTab(GuiModuleComon module, Direction side) {
		ItemStack toDrop = ItemStack.EMPTY;

		if (module instanceof ModuleEjectServer) {
			toDrop = new ItemStack(ModBlocks.ITEM_EJECT);
			this.UPGRADE_EJECT = false;
		}

		if (module instanceof ModuleItemFilterServer) {
			toDrop = new ItemStack(ModBlocks.ITEM_ITEMFILTER);
			this.UPGRADE_ITEMFILTER = false;
			this.ITEM_FILTER.dropContents(this);
		}
		if (module instanceof ModuleMachineFilterServer) {
			toDrop = new ItemStack(ModBlocks.ITEM_MACHINEFILTER);
			this.UPGRADE_MACHINEFILTER = false;
		}
		if (module instanceof ModuleTextServer) {
			if (module.getModuleID().equals("speedupgrade")) {
				toDrop = new ItemStack(ModBlocks.ITEM_SPEED);
				this.UPGRADE_SPEED = false;
			}

			if (module.getModuleID().equals("stackupgrade")) {
				toDrop = new ItemStack(ModBlocks.ITEM_BANDWIDTH);
				this.UPGRADE_STACK = false;
			}

			if (module.getModuleID().equals("sortupgrade")) {
				toDrop = new ItemStack(ModBlocks.ITEM_THOROUGH);
				this.UPGRADE_SORT = false;
			}

		}

		if (!toDrop.isEmpty())
			Containers.dropItemStack(this.getLevel(), this.getPos().getX(), this.getPos().getY(), this.getPos().getZ(), toDrop);
		// Block.popResource(world, pos, toDrop); // world.spawnEntity(new EntityItem(world, pos.getX(), pos.getY(), pos.getY(), toDrop));

		this.setChanged();
		markBlockForUpdate(this.level, this.worldPosition);
	}

	boolean updateExtract(InfoTile tile) {
		IItemHandler	handler		= null;
		// boolean didTransfer = false;

		ItemStack		extracted	= ItemStack.EMPTY;

		handler = tile.tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, this.SLOTMODE ? null : Direction.values()[this.SIDE]).orElse(null);
		if (handler == null) {
			this.hasScanned = false; // apparently need a rescan
			return false;
		}
		final boolean currentCanExtract = TransferHelper.CanExtractFrom(handler, this.SLOT, this.SLOTMODE ? this.SELECTEDSLOT : -1, this.UPGRADE_ITEMFILTER ? this.ITEM_FILTER : null);

		if (currentCanExtract) {
			extracted = TransferHelper.ExtractFrom(handler, this.SLOT, this.SLOTMODE ? this.SELECTEDSLOT : -1, this.UPGRADE_ITEMFILTER ? this.ITEM_FILTER : null, this.UPGRADE_STACK ? 64 : 1, false);
			if (!extracted.isEmpty()) {
				if (!this.SLOT.isEmpty())
					this.SLOT.grow(extracted.getCount());
				else
					this.SLOT = extracted.copy();

				return true;
			}
		} else if (this.UPGRADE_SPEED) {
			final int r = TransferHelper.GetFirstCanExtractFrom(this.MACHINELIST, this.SLOT, this.SLOTMODE ? this.SELECTEDSLOT : -1, this.SLOTMODE ? null : Direction
					.values()[this.SIDE], this.UPGRADE_ITEMFILTER ? this.ITEM_FILTER : null, this.CURRENT);
			if (r == -1)
				return false;
			this.CURRENT = r;

			handler = this.MACHINELIST.get(this.CURRENT).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, this.SLOTMODE ? null : Direction.values()[this.SIDE]).orElse(null);

			extracted = TransferHelper.ExtractFrom(handler, this.SLOT, this.SLOTMODE ? this.SELECTEDSLOT : -1, this.UPGRADE_ITEMFILTER ? this.ITEM_FILTER : null, this.UPGRADE_STACK ? 64 : 1, false);
			if (!extracted.isEmpty()) {
				if (!this.SLOT.isEmpty())
					this.SLOT.grow(extracted.getCount());
				else
					this.SLOT = extracted.copy();

				return true;
			}
		} else
			return false;

		return !extracted.isEmpty();
	}

	boolean UpdateOutput(InfoTile iTile) {
		IItemHandler	handler		= null;
		boolean			didTransfer	= false;

		// No point looping threw machines if item dont pass the filter
		if (!this.UPGRADE_ITEMFILTER || this.ITEM_FILTER.checkFilter(this.SLOT)) {
			ItemStack ret = ItemStack.EMPTY;

			// SORTING and SPEED, jump to next machine that has the item already, and can
			// accept more, or just move on if none
			if (this.UPGRADE_SORT && this.UPGRADE_SPEED) {
				if (!this.SLOTMODE) {
					if (!TransferHelper.HasTypeAndCanAcceptStack(iTile, Direction.values()[this.SIDE], this.SLOT)) {
						final int r = TransferHelper.GetFirstHasAndCanAcceptStack(this.MACHINELIST, this.SLOT, Direction.values()[this.SIDE]);
						if (r > -1)
							this.CURRENT = r;
					}
					handler = this.MACHINELIST.get(this.CURRENT).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[this.SIDE]).orElse(null);
				} else {
					if (!TransferHelper.SlotHasTypeAndCanAcceptStack(iTile, null, this.SLOT, this.SELECTEDSLOT)) {
						final int r = TransferHelper.GetFirstSlotHasAndCanAcceptStack(this.MACHINELIST, this.SLOT, this.SELECTEDSLOT);
						if (r > -1)
							this.CURRENT = r;
					}
					handler = this.MACHINELIST.get(this.CURRENT).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).orElse(null);

				}
			}
			// NO SORTING; SPEED UPGRADE (jump to next machine that can accept the item)
			else if (!this.UPGRADE_SORT && this.UPGRADE_SPEED) {
				int r = -1;
				if (!this.SLOTMODE)
					r = TransferHelper.GetFirstCanAcceptStack(this.MACHINELIST, this.SLOT, Direction.values()[this.SIDE], this.CURRENT);
				else
					r = TransferHelper.GetFirstSlotCanAcceptStack(this.MACHINELIST, this.SLOT, this.SELECTEDSLOT, this.CURRENT);

				if (r != this.CURRENT && r > -1)
					this.CURRENT = r;

				if (!this.SLOTMODE)
					handler = this.MACHINELIST.get(this.CURRENT).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[this.SIDE]).orElse(null);
				else
					handler = this.MACHINELIST.get(this.CURRENT).tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).orElse(null);
			}
			// SORTING AND NO SPEED (return if the first machine that accept the item that
			// already has this item is not the current index)
			else if (this.UPGRADE_SORT && !this.UPGRADE_SPEED) {
				int r = -1;
				if (!this.SLOTMODE)
					r = TransferHelper.GetFirstHasAndCanAcceptStack(this.MACHINELIST, this.SLOT, Direction.values()[this.SIDE]);
				else
					r = TransferHelper.GetFirstSlotHasAndCanAcceptStack(this.MACHINELIST, this.SLOT, this.SELECTEDSLOT);

				if (r > -1 && r != this.CURRENT)
					return false;

				if (!this.SLOTMODE)
					handler = iTile.tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[this.SIDE]).orElse(null);
				else
					handler = iTile.tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).orElse(null);

			} else if (!this.SLOTMODE)
				handler = iTile.tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[this.SIDE]).orElse(null);
			else
				handler = iTile.tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).orElse(null);

			if (handler == null)
				return false;

			// Do the transfer
			if (!this.SLOTMODE)
				ret = TransferHelper.insertStackToAny(handler, this.SLOT, this.UPGRADE_STACK ? 64 : 1, false);
			else
				ret = TransferHelper.insertStackToSlot(handler, this.SLOT, this.UPGRADE_STACK ? 64 : 1, this.SELECTEDSLOT);

			// Check if anything was transfered
			if (ret.getCount() != this.SLOT.getCount())
				didTransfer = true;

			this.SLOT = ret;
		}

		return didTransfer;
	}

	private UPGRADEINSTALLSTATE UpgradeInstalled() {
		this.setChanged();
		markBlockForUpdate(this.level, this.worldPosition);
		return UPGRADEINSTALLSTATE.INSTALL_OK;
	}

	public void worldBreakBlockEvent(BlockPos pos) {

		for (final Direction dir : Direction.values())
			if (pos.equals(this.worldPosition.add(dir.getNormal()))) {
				this.doRescan();
				return;
			}

		for (final InfoTile tile : this.PASSTHREWLIST)
			if (tile.worldPosition.equals(pos)) {
				this.doRescan();
				return;
			}

		for (final InfoTile tile : this.MACHINELIST)
			if (tile.worldPosition.equals(pos)) {
				this.doRescan();
				return;
			}
	}

	public void worldPlaceBlockEvent(BlockPos pos, BlockState placedBlock) {

		for (final Direction dir : Direction.values())
			if (pos.equals(this.worldPosition.add(dir.getNormal()))) {
				this.doRescan();
				return;
			}

		for (final InfoTile tile : this.PASSTHREWLIST)
			for (final Direction dir : Direction.values())
				if (tile.worldPosition.equals(pos.add(dir.getNormal()))) {
					this.doRescan();
					return;
				}

		for (final InfoTile tile : this.MACHINELIST)
			for (final Direction dir : Direction.values())
				if (tile.worldPosition.equals(pos.add(dir.getNormal()))) {
					this.doRescan();
					return;
				}

	}

	@Override
	public CompoundTag write(CompoundTag tagCompound) {
		tagCompound = this.MACHINE_FILTER.save(tagCompound);
		tagCompound = this.ITEM_FILTER.save(tagCompound);
		tagCompound.putInt("ejectside", this.EJECT_SIDE);
		tagCompound.putInt("redstonemode", this.REDSTONE_MODE);

		tagCompound.putBoolean("extract", this.EXTRACT);
		tagCompound.putBoolean("slotmode", this.SLOTMODE);
		tagCompound.putInt("side", this.SIDE);
		tagCompound.putInt("selectedslot", this.SELECTEDSLOT);

		CompoundTag stack = new CompoundTag();
		stack = this.SLOT.write(stack);
		tagCompound.put("slotstack", stack);

		tagCompound.putBoolean("upgrade_speed", this.UPGRADE_SPEED);
		tagCompound.putBoolean("upgrade_stack", this.UPGRADE_STACK);
		tagCompound.putBoolean("upgrade_redstone", this.UPGRADE_REDSTONE);
		tagCompound.putBoolean("upgrade_itemfilter", this.UPGRADE_ITEMFILTER);
		tagCompound.putBoolean("upgrade_machinefilter", this.UPGRADE_MACHINEFILTER);
		tagCompound.putBoolean("upgrade_sort", this.UPGRADE_SORT);
		tagCompound.putBoolean("upgrade_eject", this.UPGRADE_EJECT);

		return super.write(tagCompound);
	}

	@Override
	public CompoundTag writeSyncToNBT(CompoundTag tagCompound) {

		CompoundTag stack = new CompoundTag();
		stack = this.SLOT.write(stack);
		tagCompound.put("slotstack", stack);

		tagCompound.putBoolean("upgrade_speed", this.UPGRADE_SPEED);
		tagCompound.putBoolean("upgrade_stack", this.UPGRADE_STACK);
		tagCompound.putBoolean("upgrade_redstone", this.UPGRADE_REDSTONE);
		tagCompound.putBoolean("upgrade_itemfilter", this.UPGRADE_ITEMFILTER);
		tagCompound.putBoolean("upgrade_machinefilter", this.UPGRADE_MACHINEFILTER);
		tagCompound.putBoolean("upgrade_sort", this.UPGRADE_SORT);
		tagCompound.putBoolean("upgrade_eject", this.UPGRADE_EJECT);

		tagCompound = this.MACHINE_FILTER.save(tagCompound);
		tagCompound = this.ITEM_FILTER.save(tagCompound);

		return super.writeSyncToNBT(tagCompound);

	}

}
