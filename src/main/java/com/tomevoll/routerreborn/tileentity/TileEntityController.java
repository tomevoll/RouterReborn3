package com.tomevoll.routerreborn.tileentity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.iface.IStorageController;
import com.tomevoll.routerreborn.iface.IStorageNode;
import com.tomevoll.routerreborn.util.InfoTile;
import com.tomevoll.routerreborn.util.TileFilter;
import com.tomevoll.routerreborn.util.TileScanner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

/**
 * Storage controller: exposes every {@link IStorageNode} (barrel) connected through router conduits as one
 * {@link IItemHandler}, one handler slot per node. Also the menu provider of the storage terminal GUI.
 */
public class TileEntityController extends BlockEntity implements IItemHandler, IStorageController, TickableTile, MenuProvider {
	List<InfoTile>								CABLE_LIST	= new ArrayList<>();
	Map<BlockPos, TileRouterConduit>			cables		= new HashMap<>();

	List<Class<?>>								FIND_NODES	= new ArrayList<>();
	private final LazyOptional<IItemHandler>	handler		= LazyOptional.of(() -> this);
	private boolean								hasScanned	= false;
	List<InfoTile>								NODE_LIST	= new ArrayList<>();

	Map<BlockPos, IStorageNode>					nodes		= new HashMap<>();
	Class<?>[]									PASS_THREW	= { TileRouterConduit.class };
	TileScanner									SCANNER;
	TileFilter									FILTER		= new TileFilter(new ArrayList<>(), Arrays.asList(this.PASS_THREW), true);
	List<Map.Entry<BlockPos, IStorageNode>>		list		= new ArrayList<>();

	public TileEntityController(BlockPos pos, BlockState state) {
		super(ModBlocks.TILE_CONTROLLER.get(), pos, state);
		this.FIND_NODES.add(IStorageNode.class);
	}

	// ---- network of nodes ------------------------------------------------------------------------------------

	@Override
	public void addCableNode(BlockPos pos) {
		if (this.level == null || !(this.level.getBlockEntity(pos) instanceof TileRouterConduit cable))
			return;
		final boolean isNew = !this.cables.containsKey(pos);
		this.cables.put(pos, cable);
		cable.addController(this);
		if (isNew)
			this.scanForNodes();
	}

	@Override
	public void addStorageNode(BlockPos pos) {
		if (this.level == null || !(this.level.getBlockEntity(pos) instanceof IStorageNode node))
			return;
		final boolean isNew = !this.nodes.containsKey(pos);
		this.nodes.put(pos, node);
		node.addController(this);
		if (isNew) {
			this.list = new ArrayList<>(this.nodes.entrySet());
			this.scanForNodes();
		}
	}

	@Override
	public void unloadCableNode(BlockPos pos) {
		if (this.cables.remove(pos) != null) {
			this.scanForNodes();
			this.setChanged();
		}
	}

	@Override
	public void unloadStorageNode(BlockPos pos) {
		if (this.nodes.remove(pos) != null) {
			this.list = new ArrayList<>(this.nodes.entrySet());
			this.scanForNodes();
			this.setChanged();
		}
	}

	@Override
	public void TileNeighborChanged(BlockPos fromPos, @Nullable BlockEntity changed) {
		if (changed instanceof IStorageNode)
			this.addStorageNode(fromPos);
		else if (changed instanceof TileRouterConduit)
			this.addCableNode(fromPos);
	}

	private void scanForNodes() {
		if (this.level == null)
			return;
		this.SCANNER = new TileScanner();
		this.SCANNER.scanForConnectedTiles(this.FIND_NODES, this.level, this.worldPosition, 0, this.FILTER);
	}

	private void updateList() {
		this.nodes.clear();
		for (final InfoTile node : this.NODE_LIST)
			if (!node.isPassthrew && node.tile instanceof IStorageNode sn) {
				this.nodes.put(node.pos, sn);
				sn.addController(this);
			}
		this.cables.clear();
		for (final InfoTile node : this.CABLE_LIST)
			if (node.tile instanceof TileRouterConduit c) {
				this.cables.put(node.pos, c);
				c.addController(this);
			}
		this.list = new ArrayList<>(this.nodes.entrySet());
	}

	@Override
	public void onLoad() {
		super.onLoad();
		this.hasScanned = false;
	}

	@Override
	public void tick() {
		if (this.level == null || this.level.isClientSide())
			return;
		if (this.SCANNER != null) {
			if (!this.SCANNER.isDone())
				this.SCANNER.Tick();
			if (this.SCANNER.isDone()) {
				this.NODE_LIST = this.SCANNER.getObject();
				this.CABLE_LIST = this.SCANNER.getPassthrews();
				this.SCANNER = null;
				this.updateList();
			}
		}
		if (!this.hasScanned && this.level.getGameTime() % 5 == 0) {
			this.scanForNodes();
			this.hasScanned = true;
		}
	}

	/** All connected barrels that still exist (used by the storage terminal). */
	public List<TileEntityBarrel> getBarrels() {
		final List<TileEntityBarrel> barrels = new ArrayList<>();
		for (final Map.Entry<BlockPos, IStorageNode> node : this.list)
			if (node.getValue() instanceof TileEntityBarrel t && !t.isRemoved())
				barrels.add(t);
		return barrels;
	}

	// ---- IItemHandler: slot i = node i (slot 0 of the node to extract, slot 1 to insert) -----------------------

	private @Nullable IItemHandler node(int slot) {
		if (slot < 0 || slot >= this.list.size())
			return null;
		final IStorageNode n = this.list.get(slot).getValue();
		if (!(n instanceof BlockEntity be) || be.isRemoved()) {
			this.scanForNodes();
			return null;
		}
		return n instanceof IItemHandler h ? h : null;
	}

	@Override
	public int getSlots() {
		return this.list.size();
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		final IItemHandler h = this.node(slot);
		return h != null ? h.getStackInSlot(0) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		final IItemHandler h = this.node(slot);
		return h != null ? h.extractItem(0, amount, simulate) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		final IItemHandler h = this.node(slot);
		return h != null ? h.insertItem(1, stack, simulate) : stack;
	}

	@Override
	public int getSlotLimit(int slot) {
		final IItemHandler h = this.node(slot);
		return h != null ? h.getSlotLimit(0) : 0;
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		final IItemHandler h = this.node(slot);
		return h != null && h.insertItem(1, stack, true).getCount() < stack.getCount();
	}

	// ---- container-style helpers used by the storage terminal -------------------------------------------------

	public int getContainerSize() {
		return this.getSlots();
	}

	public boolean isEmpty() {
		return false;
	}

	public ItemStack getItem(int slot) {
		return this.getStackInSlot(slot);
	}

	public ItemStack decrStackSize(int index, int count) {
		return this.extractItem(index, count, false);
	}

	public ItemStack removeItemNoUpdate(int index) {
		return this.extractItem(index, 64, false);
	}

	/** Inserts the stack into the node at index (old behaviour: the result is not returned). */
	public void setItem(int index, ItemStack stack) {
		this.insertItem(index, stack, false);
	}

	public boolean canPlaceItem(int index, ItemStack stack) {
		return index > -1;
	}

	public boolean stillValid(Player player) {
		return true;
	}

	public void clear() {
	}

	// ---- capability / menu -----------------------------------------------------------------------------------

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
		if (capability == ForgeCapabilities.ITEM_HANDLER)
			return this.handler.cast();
		return super.getCapability(capability, facing);
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		this.handler.invalidate();
	}

	@Override
	public Component getDisplayName() {
		return this.getBlockState().getBlock().getName();
	}

	@Override
	public @Nullable AbstractContainerMenu createMenu(int id, Inventory playerinv, Player player) {
		return new ContainerGridBase(ModBlocks.CONTAINER_SCROLLING.get(), id, player, playerinv, this, ContainerLevelAccess.create(this.level, this.worldPosition));
	}
}
