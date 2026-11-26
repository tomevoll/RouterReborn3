package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.BlockBarrel;
import com.tomevoll.routerreborn.iface.IStorageController;
import com.tomevoll.routerreborn.iface.IStorageNode;
import com.tomevoll.routerreborn.util.TransferHelper;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class TileEntityBarrel extends BlockEntity implements TickableTile, IItemHandler, IStorageNode {
	public static void markBlockForUpdate(Level world, BlockPos pos) {
		if (world.isClientSide)
			return;

		world.markAndNotifyBlock(pos, world.getChunkAt(pos), world.getBlockState(pos), world.getBlockState(pos), 3, 0);
		// ((ServerWorld) world).blockEntityChanged(pos, null);
	}

	List<IStorageController>						controllers			= new ArrayList<IStorageController>();
	Direction										dir					= null;
	protected LazyOptional<? extends IItemHandler>	handler				= LazyOptional.of(() -> this);
	private boolean									hasChanged			= false;
	public int										itemCount			= 0;
	private int										lastActivation		= 0;
	ItemStack										lastInserted		= ItemStack.EMPTY;
	public boolean									locked				= false;
	private String									rendertextItemName	= "";
	private String									rendertextTop		= "";
	public ItemStack								slot				= ItemStack.EMPTY;
	public float									textAlpha			= 0.0f;

	public int										tier				= 1;

	public TileEntityBarrel() {
		super(ModBlocks.TILE_BARREL);
	}

	public TileEntityBarrel(int tier) {
		super(ModBlocks.TILE_BARREL);

		this.tier = tier;
	}

	@Override
	public void addController(IStorageController controller) {
		if (!this.controllers.contains(controller))
			this.controllers.add(controller);
	}

	public void blockActivated(Player player, InteractionHand handIn) {
		if (this.lastActivation > 0) {
			int finslot = 0;
			while (finslot > -1) {
				finslot = player.inventory.findSlotMatchingUnusedItem(this.lastInserted.isEmpty() ? this.slot : this.lastInserted);
				if (finslot > -1) {
					ItemStack res = player.inventory.items.get(finslot);
					res = this.insertItem(1, res.copy(), false);
					if (!res.isEmpty()) {
						player.inventory.items.set(finslot, res.copy());
						break;
					} else
						player.inventory.items.set(finslot, ItemStack.EMPTY);
				}
			}

			return;
		} else {
			final ItemStack current = player.getItemInHand(handIn);
			if (this.matches(current, this.slot) || (this.slot.isEmpty() || TransferHelper.oredictMatch(current, this.slot))) {
				this.lastActivation = 20;
				this.lastInserted = current.copy();
				player.setItemInHand(handIn, this.insertItem(1, current, false, true));
				return;
			}

		}
		this.lastInserted = ItemStack.EMPTY;

	}

	public void blockClicked(Player player) {
		if (this.itemCount > 0)
			if (player.isShiftKeyDown())
				ItemHandlerHelper.giveItemToPlayer(player, this.extractItem(0, this.itemCount, false));
			else
				ItemHandlerHelper.giveItemToPlayer(player, this.extractItem(0, 1, false));

	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {

		if (slot == 0) {
			final ItemStack toExtract = this.slot.copy();
			toExtract.setCount(Math.min(Math.min(amount, this.itemCount), this.slot.getMaxStackSize()));

			if (!simulate) {
				this.itemCount -= toExtract.getCount();
				if (this.itemCount <= 0 && !this.locked) {
					this.slot = ItemStack.EMPTY;
					this.itemCount = 0;
				}

				this.setChanged();
				markBlockForUpdate(this.level, this.worldPosition);
			}

			return toExtract;
		}

		return ItemStack.EMPTY;

	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
		if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
			return this.handler.cast();

		return super.getCapability(cap, side);
	}

	public Direction getDir() {

		if (this.dir == null)
			this.dir = this.getBlockState().get(BlockBarrel.FACING);
		return this.dir;
	}

	@Override
	public int getItemCount() {
		return this.itemCount;
	}

	@Override
	public ItemStack getCarried() {
		ItemStack stack = this.slot.copy();
		stack.setCount(this.itemCount);
		return stack;


	}

	@Override
	public ItemStack getItemType() {
		return this.slot;
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public double getViewDistance() {
		return 32.0D;
	}

	public String getRenderTextItemNAme() {
		this.hasChanged = false;
		return this.rendertextItemName;
	}

	public String getRenderTextTop() {
		return this.rendertextTop;
	}

	@Override
	public int getSlotLimit(int slot) {
		if (slot == 0)
			return this.slot.getMaxStackSize() * this.getTierLimit();
		else
			return this.slot.getMaxStackSize();
	}

	@Override
	public int getSlots() {
		return 2;
	}

	@Override
	public ItemStack getItem(int slot) {
		if (slot == 0) {
			final ItemStack toret = this.slot.copy();
			toret.setCount(this.itemCount);
			return toret;
		} else
			return ItemStack.EMPTY;
	}

	public int getTierLimit() {
		switch (this.tier) {
		case 1:
			return 64;
		case 2:
			return 1024;

		case 3:
			return 8096;
		}
		return 0;
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		CompoundTag syncData = new CompoundTag();

		syncData = this.write(syncData);
		return new ClientboundBlockEntityDataPacket(this.getPos(), 0, syncData);
	}

	// server
	@Override
	public CompoundTag getUpdateTag() {
		CompoundTag syncData = super.getUpdateTag();

		if (syncData == null)
			syncData = new CompoundTag();
		this.write(syncData);
		return syncData;
	}

	// client
	@Override
	public void handleUpdateTag(BlockState state, CompoundTag tag) {
		super.handleUpdateTag(state, tag);

		// if (!this.isRemoved())
		// readSyncFromNBT(tag);

	}

	public boolean hasChanged() {
		return this.hasChanged;
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		return this.insertItem(slot, stack, simulate, false);
	}

	public ItemStack insertItem(int slot, ItemStack stack1, boolean simulate, boolean ignoreLock) {

		final ItemStack stack = stack1.copy();
		if (slot == 1)
			if (((stack.sameItem(this.slot) && this.matches(stack, this.slot)) || TransferHelper.oredictMatch(stack, this.slot)) || (this.slot.isEmpty() && (!this.locked || ignoreLock))) {
				int maxItems = (this.getTierLimit() * this.slot.getMaxStackSize()) - this.itemCount;

				maxItems = Math.min(maxItems, stack.getMaxStackSize());
				if (maxItems > 0) {
					final int toinsert = Math.min(maxItems, stack.getCount());

					if (!simulate) {

						this.itemCount += toinsert;
						if (this.slot.isEmpty()) {
							this.itemCount = toinsert;
							this.slot = stack.copy();
							this.slot.setCount(1);
						}
						this.setChanged();
						markBlockForUpdate(this.level, this.worldPosition);
					}
					stack.shrink(toinsert);
					return stack;
				}
			}

		return stack;
	}

	private boolean matches(ItemStack other, ItemStack other2) {
		if ((other2.getItem() != other.getItem()) || (other2.getTag() == null && other.getTag() != null))
			return false;
		else
			return (other2.getTag() == null || other2.getTag().equals(other.getTag())) && other2.areCapsCompatible(other);
	}

	@Override
	public boolean mayPlace(int slot, ItemStack stack) {
		if (slot == 0)
			return false;

		return ((stack.sameItem(this.slot) && ItemStack.tagMatches(stack, this.slot)) || TransferHelper.oredictMatch(this.slot, stack)) || (this.slot.isEmpty() && !this.locked);

	}

	public void lockUnlock(Player player, InteractionHand handIn) {
		this.locked = !this.locked;
		if (!this.locked & this.itemCount == 0)
			this.slot = ItemStack.EMPTY;

		this.setChanged();
		markBlockForUpdate(this.level, this.worldPosition);
	}

	@Override
	public void setChanged() {
		super.setChanged();
		this.updateBarrelString();
		this.hasChanged = true;

	}

	@Override
	public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
		super.onDataPacket(net, pkt);
		if (!this.isRemoved())
			this.read(this.getBlockState(), pkt.getTag());

	}

	@Override
	public void read(BlockState state, CompoundTag nbt) {
		super.read(state, nbt);

		this.tier = nbt.getInt("tier");

		final CompoundTag itemslot = nbt.getCompound("slot");
		this.slot = ItemStack.read(itemslot);

		this.itemCount = nbt.getInt("itemcount");
		this.locked = nbt.getBoolean("locked");
		this.updateBarrelString();

	}

	@Override
	public void remove() {
		for (final IStorageController controller : this.controllers)
			controller.unloadStorageNode(this.worldPosition);

		super.remove();
	}

	public void setTextAlpha(float f) {
		this.textAlpha = f;
	}

	@Override
	public void tick() {
		this.textAlpha -= 0.02f;

		if (this.textAlpha < 0.01f)
			this.textAlpha = 0.01f;

		this.lastActivation--;
		if (this.lastActivation < 0)
			this.lastActivation = 0;

	}

	@Override
	public void TileNeighborChanged(BlockPos position, BlockEntity changed) {
		if (changed instanceof IStorageNode)
			for (final IStorageController controller : this.controllers)
				controller.addStorageNode(position);
		else if (changed instanceof TileRouterConduit)
			for (final IStorageController controller : this.controllers)
				controller.addCableNode(position);

	}

	private void updateBarrelString() {

		if (!this.hasLevel() || !this.level.isClientSide)
			return;
		final int	itmc	= this.itemCount;

		final int	stacks	= (int) Math.floor(itmc / this.slot.getMaxStackSize());
		final int	items	= itmc - (stacks * this.slot.getMaxStackSize());

		this.rendertextTop = "(" + stacks + " * " + this.slot.getMaxStackSize() + ") " + items;
		this.rendertextItemName = this.slot.getDisplayName().getString();
		this.hasChanged = true;
	}

	@Override
	public CompoundTag write(CompoundTag compound) {
		compound.putInt("tier", this.tier);

		CompoundTag itemslot = new CompoundTag();
		itemslot = this.slot.write(itemslot);

		compound.put("slot", itemslot);
		compound.putInt("itemcount", this.itemCount);
		compound.putBoolean("locked", this.locked);

		return super.write(compound);
	}


}
