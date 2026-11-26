package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.iface.IChestUpgrade;
import com.tomevoll.routerreborn.util.ChestUtil;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

public class TileSpecialChest extends TileSpecialChestBase implements WorldlyContainer {

	private final int									CHEST_SIZE	= 27;
	boolean												hadInit		= false;
	protected LazyOptional<? extends IItemHandler>[]	handlers	= SidedInvWrapper.create(this, Direction.values());
	public BlockEntity[]									invs		= new BlockEntity[6];
	public ItemStack[][]								upgrades	= new ItemStack[6][9];

	public TileSpecialChest() {
		super(ModBlocks.CHEST_TILE);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);

		for (int i = 0; i < this.upgrades.length; i++)
			for (int j = 0; j < this.upgrades[i].length; j++)
				this.upgrades[i][j] = ItemStack.EMPTY;
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack item, Direction side) {

		if (side != null)

			return ChestUtil.checkFilter(item, this.upgrades[side.getIndex()]);
		else
			return true;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack item, Direction direction) {
		if (direction != null)
			return ChestUtil.checkFilter(item, this.upgrades[direction.getIndex()]);
		else
			return true;
	}

	@Override
	public net.minecraft.world.item.ItemStack decrStackSize(int index, int count) {
		if (index < this.CHEST_SIZE)
			return super.decrStackSize(index, count);
		else {
			final int	i		= (index) - this.CHEST_SIZE;
			final int	side	= (int) Math.floor(i / 9);
			final int	ii		= i - (side * 9);
			return this.upgrades[side][ii].split(count);
		}
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
		if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && side != null)
			return this.handlers[side.getIndex()].cast();

		return super.getCapability(cap, side);
	}

	@Override
	public int getContainerSize() {
		return this.CHEST_SIZE;
	}

	@Override
	public int getContainerSize(int side) {
		return this.CHEST_SIZE;
	}

	@Override
	public int[] getSlotsForFace(Direction side) {

		final int[] slots = new int[this.getContainerSize()];
		for (int i = 0; i < this.getContainerSize(); i++)
			slots[i] = i;

		return slots;
	}

	@Override
	public ItemStack getItem(int index) {
		if (index < this.CHEST_SIZE)
			return super.getItem(index);
		else {
			final int	i		= (index) - this.CHEST_SIZE;
			final int	side	= (int) Math.floor(i / 9);
			final int	ii		= i - (side * 9);
			return this.upgrades[side][ii];
		}
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		if (index < this.CHEST_SIZE)
			return super.canPlaceItem(index, stack);
		else
			return false;
	}

	@Override
	public void read(BlockState state, CompoundTag compound) {

		super.read(state, compound);

		ListTag lst = compound.getList("upgrades", Constants.NBT.TAG_COMPOUND);

		for (int i = 0; i < lst.size(); i++) {
			final CompoundTag	tag		= lst.getCompound(i);

			final ListTag		slotlst	= tag.getList("slots", Constants.NBT.TAG_COMPOUND);
			for (int x = 0; x < slotlst.size(); x++) {
				final CompoundTag	slot	= slotlst.getCompound(x);

				final byte			islot	= slot.getByte("Slot");
				this.upgrades[i][islot] = ItemStack.read(slot);
			}

		}

		lst = compound.getList("slots", Constants.NBT.TAG_COMPOUND);

		for (int i = 0; i < lst.size(); i++) {
			final CompoundTag slot = lst.getCompound(i);
			this.items.set(i, ItemStack.read(slot));

		}

	}

	@Override
	public void remove() {
		super.remove();
		for (final LazyOptional<? extends IItemHandler> handler : this.handlers)
			handler.invalidate();
	}

	/**
	 * Removes a stack from the given slot and returns it.
	 */
	@Override
	public ItemStack removeItemNoUpdate(int index) {
		if (index < this.CHEST_SIZE)
			return super.removeItemNoUpdate(index);
		else {
			final int		i		= (index) - this.CHEST_SIZE;
			final int		side	= (int) Math.floor(i / 9);
			final int		ii		= i - (side * 9);
			final ItemStack	ret		= this.upgrades[side][ii].copy();
			this.upgrades[side][ii] = ItemStack.EMPTY;
			return ret;
		}
	}

	/**
	 * Sets the given item stack to the specified slot in the inventory (can be crafting or armor sections).
	 */
	@Override
	public void setItem(int index, ItemStack stack) {
		if (index < this.CHEST_SIZE)
			super.setItem(index, stack);
		else {
			final int	i		= (index) - this.CHEST_SIZE;
			final int	side	= (int) Math.floor(i / 9);
			final int	ii		= i - (side * 9);
			this.upgrades[side][ii] = stack;
		}
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.level.isClientSide) {

			if (this.hadInit == false) {
				this.TileNeighborChanged(null, null);
				this.hadInit = true;
			}

			if (!this.level.isClientSide && this.level.getGameTime() % 2 == 0)
				for (int side = 0; side < this.upgrades.length; side++)
					for (int slot = 0; slot < this.upgrades[side].length; slot++) {
						final ItemStack upg = this.upgrades[side][slot];
						if (upg != null && upg.getItem() instanceof IChestUpgrade)
							((IChestUpgrade) upg.getItem()).doUpgradeUpdate(this.level, side, this.upgrades[side], this, upg, this.invs);
					}
		}
	}

	@Override
	public void TileNeighborChanged(BlockPos target, BlockEntity t) {

		if (!this.level.isClientSide) {
			this.invs = new BlockEntity[6];
			for (int i = 0; i < Direction.values().length; i++) {
				final Direction		dir		= Direction.values()[i];

				final BlockEntity	tile	= this.level.getBlockEntity(this.worldPosition.add(dir.getNormal()));
				if (tile instanceof Container || tile != null && tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[dir.getOpposite().getIndex()]).isPresent())
					this.invs[dir.getIndex()] = tile;
				// this.hadInit = true;

			}
		}
	}

	@Override
	public CompoundTag write(CompoundTag compound) {
		compound = super.write(compound);

		final ListTag list = new ListTag();

		for (final ItemStack[] upgrade : this.upgrades) {
			final CompoundTag	tag		= new CompoundTag();
			final ListTag		slots	= new ListTag();
			for (int slot = 0; slot < upgrade.length; slot++) {
				final CompoundTag itm = new CompoundTag();
				itm.putByte("Slot", (byte) slot);
				if (upgrade[slot] != null)
					upgrade[slot].write(itm);
				else
					// new
					// ItemStack(RouterReborn.itemChestUpgradeEject).save(itm);
					ItemStack.EMPTY.write(itm);

				slots.add(itm);
				// }
			}
			tag.put("slots", slots);
			list.add(tag);
		}

		compound.put("upgrades", list);

		final ListTag slots = new ListTag();
		for (int i = 0; i < this.CHEST_SIZE; i++) {
			final CompoundTag itm = new CompoundTag();
			itm.putByte("Slot", (byte) i);
			if (this.getItem(i) != null)
				this.getItem(i).write(itm);
			else
				ItemStack.EMPTY.write(itm);

			slots.add(itm);

		}

		compound.put("slots", slots);

		return compound;
	}
}
