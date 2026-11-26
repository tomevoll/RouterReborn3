package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.iface.IStorageController;
import com.tomevoll.routerreborn.iface.IStorageNode;
import com.tomevoll.routerreborn.util.InfoTile;
import com.tomevoll.routerreborn.util.TileFilter;
import com.tomevoll.routerreborn.util.TileScanner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

public class TileEntityController extends BlockEntity implements IItemHandler, IStorageController, TickableTile, MenuProvider {
	List<InfoTile>								CABLE_LIST	= new ArrayList<InfoTile>();
	Map<BlockPos, TileRouterConduit>			cables		= new HashMap<BlockPos, TileRouterConduit>();

	List<Class<?>>								FIND_NODES	= new ArrayList<Class<?>>();
	private final LazyOptional<IItemHandler>	handler		= LazyOptional.create(() -> this);
	private boolean								hasScanned	= false;
	List<InfoTile>								NODE_LIST	= new ArrayList<InfoTile>();

	Map<BlockPos, IStorageNode>					nodes		= new HashMap<BlockPos, IStorageNode>();
	Class<?>[]									PASS_THREW	= { TileRouterConduit.class };
	TileScanner									SCANNER;
	TileFilter									FILTER		= new TileFilter(new ArrayList<String>(), Arrays.asList(this.PASS_THREW), true);
	List<Map.Entry<BlockPos, IStorageNode>>		list		= new ArrayList<>(nodes.entrySet());

	public TileEntityController() {
		super(ModBlocks.TILE_CONTROLLER);
		this.FIND_NODES.clear();
		this.FIND_NODES.add(IStorageNode.class);
	}

	@Override
	public void addCableNode(BlockPos pos) {
		final BlockEntity tile = this.level.getBlockEntity(pos);
		if (tile != null && tile instanceof TileRouterConduit)
			if (!this.nodes.containsKey(pos)) {
				this.cables.put(pos, (TileRouterConduit) tile);
				((TileRouterConduit) tile).addController(this);
				this.scanForNodes();
				list = new ArrayList<>(nodes.entrySet());
			} else {
				this.cables.replace(pos, (TileRouterConduit) tile);
				((TileRouterConduit) tile).addController(this);
			}
	}

	@Override
	public void addStorageNode(BlockPos pos) {
		final BlockEntity tile = this.level.getBlockEntity(pos);
		if (tile != null && tile instanceof IStorageNode)
			if (!this.nodes.containsKey(pos)) {
				this.nodes.put(pos, (IStorageNode) tile);
				((IStorageNode) tile).addController(this);
				this.scanForNodes();
				list = new ArrayList<>(nodes.entrySet());
			} else {
				this.nodes.replace(pos, (IStorageNode) tile);
				((IStorageNode) tile).addController(this);
			}
	}

	private boolean checkHandler(int slot) {
		if (slot >= list.size())
			return false;
		if (slot < 0)
			return false;

		final BlockEntity tile = ((BlockEntity) this.list.get(slot).getValue());
		if (tile == null || tile.isRemoved()) {
			this.scanForNodes();
			return false;
		}
		return true;
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {

		return this.checkHandler(slot) ? ((IItemHandler) this.list.get(slot).getValue()).extractItem(0, amount, simulate) : ItemStack.EMPTY;
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction facing) {

		if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
			return this.handler.cast();
		return super.getCapability(capability, facing);
	}

	@Override
	public int getSlotLimit(int slot) {
		return 0;
	}

	@Override
	public int getSlots() {

		return this.nodes.size();

	}


	public int getContainerSize() {
		return this.nodes.size();
	}


	public boolean isEmpty() {
		return false;
	}

	@Override
	public ItemStack getItem(int slot) {

		return this.checkHandler(slot) ? ((IItemHandler) this.list.get(slot).getValue()).getItem(0) : ItemStack.EMPTY;

	}


	public ItemStack decrStackSize(int index, int count) {

		return extractItem(index, count, false);

	}


	public ItemStack removeItemNoUpdate(int index) {

		return extractItem(index, 64, false);

	}


	public void setItem(int index, ItemStack stack) {

		((TileEntityBarrel) this.list.get(index).getValue()).insertItem(1, stack, false);
		// ((TileEntityBarrel) this.list.get(index).getValue()).slot = stack;

	}

	public boolean canPlaceItem(int index, ItemStack stack) {
		return index > -1;
	}


	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {

		return this.checkHandler(slot) ? ((IItemHandler) this.list.get(slot).getValue()).insertItem(1, stack, simulate) : stack;

	}

	@Override
	public boolean mayPlace(int slot, ItemStack stack) {
		return this.checkHandler(slot) ? ((IItemHandler) this.list.get(slot).getValue()).insertItem(1, stack, true).getCount() < stack.getCount() : false;
	}

	@Override
	public void onLoad() {
		this.hasScanned = false;
	}

	private void scanForNodes() {
		this.SCANNER = new TileScanner();
		this.SCANNER.scanForConnectedTiles(this.FIND_NODES, this.level, this.worldPosition, 0, this.FILTER);

	}

	@Override
	public void tick() {
		if (!this.level.isClientSide) {
			if (this.SCANNER != null) {
				if (!this.SCANNER.isDone())
					this.SCANNER.Tick();
				// check if done now

				if (this.SCANNER.isDone()) {
					this.NODE_LIST = this.SCANNER.getObject();
					this.CABLE_LIST = this.SCANNER.getPassthrews();
					this.SCANNER = null;

					this.updateList();
				}
			}
			if (this.level.getLevelData().getGameTime() % 5 == 0)
				if (!this.hasScanned) {
					this.scanForNodes();
					this.hasScanned = true;
				}
		}

	}

	@Override
	public void TileNeighborChanged(BlockPos fromPos, BlockEntity changed) {
		if (changed instanceof IStorageNode)
			this.addStorageNode(fromPos);
		else if (changed instanceof TileRouterConduit)
			this.addCableNode(fromPos);

	}

	@Override
	public void unloadCableNode(BlockPos pos) {
		if (this.cables.containsKey(pos)) {
			this.cables.remove(pos);
			this.scanForNodes();
			this.setChanged();
		}
	}

	@Override
	public void unloadStorageNode(BlockPos pos) {

		if (this.nodes.containsKey(pos)) {
			this.nodes.remove(pos);
			this.scanForNodes();
			this.setChanged();
		}
	}

	private void updateList() {
		this.nodes.clear();
		for (final InfoTile node : this.NODE_LIST)
			if (!node.isPassthrew) {
				this.nodes.put(node.worldPosition, (IStorageNode) node.tile);
				((IStorageNode) node.tile).addController(this);
			}
		this.cables.clear();

		for (final InfoTile node : this.CABLE_LIST) {
			this.cables.put(node.worldPosition, (TileRouterConduit) node.tile);
			((TileRouterConduit) node.tile).addController(this);

		}
		list = new ArrayList<>(nodes.entrySet());
	}

	@Override
	public Component getDisplayName() {
		return new TextComponent("override getDisplayName in the BlockEntity");
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int id, Inventory playerinv, Player player) {
		return new ContainerGridBase(ModBlocks.CONTAINER_SCROLLING, id, player, playerinv, this, ContainerLevelAccess.create(world,getPos()));
	}

	public List<TileEntityBarrel> getBarrels()
	{
		List<TileEntityBarrel> barrels = new ArrayList<>();
		for (Map.Entry<BlockPos, IStorageNode> node: list)
		{
		 TileEntityBarrel t = (TileEntityBarrel) node.getValue();
		 if(!t.isRemoved())
		 {
		 	barrels.add(t);
		 }
		}
		return barrels;

	}




	public void clear() {

	}
}
