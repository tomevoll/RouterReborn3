package com.tomevoll.routerreborn.tileentity;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.BlockBarrel;
import com.tomevoll.routerreborn.iface.IStorageController;
import com.tomevoll.routerreborn.iface.IStorageNode;
import com.tomevoll.routerreborn.util.TransferHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Single-item mass storage. Handler slot 0 = extract (shows the whole stored amount), slot 1 = insert.
 */
public class TileEntityBarrel extends BlockEntity implements TickableTile, IItemHandler, IStorageNode {

	List<IStorageController>					controllers			= new ArrayList<>();
	@Nullable Direction							dir					= null;
	protected final LazyOptional<IItemHandler>	handler				= LazyOptional.of(() -> this);
	private boolean								hasChanged			= false;
	public int									itemCount			= 0;
	private int									lastActivation		= 0;
	ItemStack									lastInserted		= ItemStack.EMPTY;
	public boolean								locked				= false;
	private String								rendertextItemName	= "";
	private String								rendertextTop		= "";
	public ItemStack							slot				= ItemStack.EMPTY;
	public float								textAlpha			= 0.0f;

	public int									tier				= 1;

	public TileEntityBarrel(BlockPos pos, BlockState state) {
		super(ModBlocks.TILE_BARREL.get(), pos, state);
		if (state.hasProperty(BlockBarrel.TIER))
			this.tier = state.getValue(BlockBarrel.TIER);
	}

	@Override
	public void addController(IStorageController controller) {
		if (!this.controllers.contains(controller))
			this.controllers.add(controller);
	}

	/** Right click: insert the held stack; a second click within a second inserts all matching items. */
	public void blockActivated(Player player, InteractionHand handIn) {
		if (this.lastActivation > 0) {
			final NonNullList<ItemStack> inv = player.getInventory().getNonEquipmentItems();
			final ItemStack match = this.lastInserted.isEmpty() ? this.slot : this.lastInserted;
			if (match.isEmpty())
				return;
			for (int i = 0; i < inv.size(); i++) {
				final ItemStack s = inv.get(i);
				if (s.isEmpty() || !ItemStack.isSameItemSameComponents(match, s))
					continue;
				final ItemStack res = this.insertItem(1, s.copy(), false);
				inv.set(i, res);
				if (!res.isEmpty())
					break;
			}
			player.getInventory().setChanged();
			return;
		}
		final ItemStack current = player.getItemInHand(handIn);
		if (!current.isEmpty() && (this.slot.isEmpty() || ItemStack.isSameItemSameComponents(current, this.slot) || TransferHelper.oredictMatch(current, this.slot))) {
			this.lastActivation = 20;
			this.lastInserted = current.copy();
			player.setItemInHand(handIn, this.insertItem(1, current, false, true));
			return;
		}
		this.lastInserted = ItemStack.EMPTY;
	}

	/** Left click: take one item, or a stack when sneaking. */
	public void blockClicked(Player player) {
		if (this.itemCount > 0)
			ItemHandlerHelper.giveItemToPlayer(player, this.extractItem(0, player.isShiftKeyDown() ? this.itemCount : 1, false));
	}

	public void lockUnlock(Player player, InteractionHand handIn) {
		this.locked = !this.locked;
		if (!this.locked && this.itemCount == 0)
			this.slot = ItemStack.EMPTY;
		this.markDirtyAndSync();
	}

	// ---- IItemHandler ----------------------------------------------------------------------------------------

	@Override
	public int getSlots() {
		return 2;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return slot == 0 ? this.getItemStack() : ItemStack.EMPTY;
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (slot != 0 || this.slot.isEmpty() || this.itemCount <= 0)
			return ItemStack.EMPTY;
		final ItemStack toExtract = this.slot.copyWithCount(Math.min(Math.min(amount, this.itemCount), this.slot.getMaxStackSize()));
		if (!simulate && !toExtract.isEmpty()) {
			this.itemCount -= toExtract.getCount();
			if (this.itemCount <= 0) {
				this.itemCount = 0;
				if (!this.locked)
					this.slot = ItemStack.EMPTY;
			}
			this.markDirtyAndSync();
		}
		return toExtract;
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		return this.insertItem(slot, stack, simulate, false);
	}

	public ItemStack insertItem(int slot, ItemStack stack1, boolean simulate, boolean ignoreLock) {
		final ItemStack stack = stack1.copy();
		if (slot != 1 || stack.isEmpty())
			return stack;
		final boolean accepts = this.slot.isEmpty() ? !this.locked || ignoreLock
				: ItemStack.isSameItemSameComponents(stack, this.slot) || TransferHelper.oredictMatch(stack, this.slot);
		if (!accepts)
			return stack;

		final int maxStack = this.slot.isEmpty() ? stack.getMaxStackSize() : this.slot.getMaxStackSize();
		final int maxItems = Math.min(this.getTierLimit() * maxStack - this.itemCount, stack.getMaxStackSize());
		if (maxItems <= 0)
			return stack;
		final int toinsert = Math.min(maxItems, stack.getCount());
		if (!simulate) {
			if (this.slot.isEmpty()) {
				this.slot = stack.copyWithCount(1);
				this.itemCount = 0;
			}
			this.itemCount += toinsert;
			this.markDirtyAndSync();
		}
		stack.shrink(toinsert);
		return stack;
	}

	@Override
	public int getSlotLimit(int slot) {
		return slot == 0 ? this.slot.getMaxStackSize() * this.getTierLimit() : this.slot.getMaxStackSize();
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		if (slot == 0)
			return false;
		return this.slot.isEmpty() ? !this.locked : ItemStack.isSameItemSameComponents(stack, this.slot) || TransferHelper.oredictMatch(this.slot, stack);
	}

	// ---- IStorageNode ----------------------------------------------------------------------------------------

	@Override
	public int getItemCount() {
		return this.itemCount;
	}

	@Override
	public ItemStack getItemStack() {
		return this.slot.isEmpty() ? ItemStack.EMPTY : this.slot.copyWithCount(this.itemCount);
	}

	@Override
	public ItemStack getItemType() {
		return this.slot;
	}

	@Override
	public void TileNeighborChanged(BlockPos position, @Nullable BlockEntity changed) {
		if (changed instanceof IStorageNode)
			for (final IStorageController controller : this.controllers)
				controller.addStorageNode(position);
		else if (changed instanceof TileRouterConduit)
			for (final IStorageController controller : this.controllers)
				controller.addCableNode(position);
	}

	// ---- misc ------------------------------------------------------------------------------------------------

	public int getTierLimit() {
		return switch (this.tier) {
		case 1 -> 64;
		case 2 -> 1024;
		case 3 -> 8096;
		default -> 0;
		};
	}

	public Direction getDir() {
		if (this.dir == null)
			this.dir = this.getBlockState().getValue(BlockBarrel.FACING);
		return this.dir;
	}

	public String getRenderTextItemNAme() {
		this.hasChanged = false;
		return this.rendertextItemName;
	}

	public String getRenderTextTop() {
		return this.rendertextTop;
	}

	public boolean hasChanged() {
		return this.hasChanged;
	}

	public void setTextAlpha(float f) {
		this.textAlpha = f;
	}

	@Override
	public void tick() {
		this.textAlpha = Math.max(0.01f, this.textAlpha - 0.02f);
		if (this.lastActivation > 0)
			this.lastActivation--;
	}

	/** The item this barrel drops: keeps contents/lock in minecraft:block_entity_data like the old BlockEntityTag. */
	public ItemStack createDropStack() {
		final ItemStack toDrop = new ItemStack(this.getBlockState().getBlock());
		if ((this.locked || this.itemCount > 0) && this.level != null) {
			final TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, this.level.registryAccess());
			this.saveCustomOnly(out);
			BlockItem.setBlockEntityData(toDrop, this.getType(), out);
		}
		return toDrop;
	}

	/** Copy the stored contents from another barrel (used when upgrading the tier in place). */
	public void copyContentsFrom(ItemStack slot, int itemCount, boolean locked) {
		this.slot = slot;
		this.itemCount = itemCount;
		this.locked = locked;
		this.markDirtyAndSync();
	}

	@Override
	public void setChanged() {
		super.setChanged();
		this.updateBarrelString();
		this.hasChanged = true;
	}

	private void markDirtyAndSync() {
		this.setChanged();
		if (this.level != null && !this.level.isClientSide()) {
			final BlockState s = this.getBlockState();
			this.level.sendBlockUpdated(this.worldPosition, s, s, 3);
		}
	}

	private void updateBarrelString() {
		if (this.level == null || !this.level.isClientSide())
			return;
		final int max = Math.max(1, this.slot.getMaxStackSize());
		final int stacks = this.itemCount / max;
		final int items = this.itemCount - stacks * max;
		this.rendertextTop = "(" + stacks + " * " + max + ") " + items;
		this.rendertextItemName = this.slot.getHoverName().getString();
		this.hasChanged = true;
	}

	// ---- capability ------------------------------------------------------------------------------------------

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
		if (cap == ForgeCapabilities.ITEM_HANDLER)
			return this.handler.cast();
		return super.getCapability(cap, side);
	}

	@Override
	public void setRemoved() {
		for (final IStorageController controller : this.controllers)
			controller.unloadStorageNode(this.worldPosition);
		super.setRemoved();
		this.handler.invalidate();
	}

	// ---- save / sync -----------------------------------------------------------------------------------------

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		this.tier = in.getIntOr("tier", this.tier);
		this.slot = in.read("slot", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.itemCount = in.getIntOr("itemcount", 0);
		this.locked = in.getBooleanOr("locked", false);
		this.updateBarrelString();
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putInt("tier", this.tier);
		out.storeNullable("slot", ItemStack.CODEC, this.slot.isEmpty() ? null : this.slot);
		out.putInt("itemcount", this.itemCount);
		out.putBoolean("locked", this.locked);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return this.saveCustomOnly(registries);
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
