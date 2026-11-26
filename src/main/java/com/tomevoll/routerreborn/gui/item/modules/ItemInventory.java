package com.tomevoll.routerreborn.gui.item.modules;

import com.tomevoll.routerreborn.gui.item.container.ItemContainerBase;

import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraftforge.common.util.Constants;

public class ItemInventory implements MenuProvider, AbstractContainerMenu {

	public static final int		INV_SIZE	= 9;
	public boolean				doEject		= false;
	private final ItemStack[]	inventory	= new ItemStack[INV_SIZE];
	private final ItemStack		invItem;
	public int					mode		= 0;
	private String				name		= "Advanced Packager";
	public int					side		= 6;
	protected String			uniqueID;

	public ItemInventory(ItemStack stack) {
		this.invItem = stack;
		this.name = stack.getDisplayName().getString();
		this.token = "";
		// Create a new NBT Tag Compound if one doesn't already exist, or you will crash
		for (int i = 0; i < this.inventory.length; i++)
			this.inventory[i] = ItemStack.EMPTY;

		if (!stack.hasTag()) {
			stack.setTag(new CompoundTag());
			this.token = UUID.randomUUID().toString();
			// save(stack);
		}

		// note that it's okay to use stack instead of invItem right there
		// both reference the same memory location, so whatever you change using
		// either reference will change in the other

		// Read the inventory contents from NBT
		this.readFromNBT(stack.getTag());

	}

	@Override
	public void clear() {

	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
		final ItemStack item = player.getItemInHand(player.getUsedItemHand());
		return new ItemContainerBase(id, player.blockPosition(), player.level, playerInv, item);

	}

	@Override
	public ItemStack decrStackSize(int index, int count) {

		final ItemStack toRet = this.inventory[index].split(count);
		this.setChanged();
		return toRet;
	}

	@Override
	public Component getDisplayName() {
		return new TextComponent(this.name);
	}

	@Override
	public int getContainerSize() {
		return this.inventory.length;
	}

	@Override
	public ItemStack getItem(int index) {
		return this.inventory[index];
	}

	@Override
	public boolean isEmpty() {
		return false;
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {

		return true;
	}

	@Override
	public boolean stillValid(Player player) {

		return true;
	}

	@Override
	public void setChanged() {
		if (!this.invItem.isEmpty())
			this.save(this.invItem);
	}

	public void readFromNBT(CompoundTag compound) {

		if ("".equals(this.token)) {
			// try to read unique ID from NBT
			this.token = compound.getString("uniqueID");
			// if it's still "", assign a new one:
			if ("".equals(this.token))
				this.token = UUID.randomUUID().toString();
		}

		if (compound.contains("side"))
			this.direction = compound.getInt("side");
		else
			this.direction = 6;

		this.doEject = compound.getBoolean("doeject");
		this.mode = compound.getInt("mode");

		// Gets the custom taglist we wrote to this compound, if any
		// 1.7.2 change to compound.getTagList("ItemInventory", Constants.NBT.TAG_COMPOUND);
		final ListTag items = compound.getList("ItemInventory", Constants.NBT.TAG_COMPOUND);

		for (int i = 0; i < items.size(); ++i) {
			// 1.7.2 change to items.getCompoundTagAt(i)
			final CompoundTag	item	= items.getCompound(i);
			final int			slot	= item.getInt("iSlot");

			// Just double-checking that the saved slot index is within our inventory array bounds
			if (slot >= 0 && slot < this.getContainerSize())
				this.inventory[slot] = ItemStack.read(item);
		}
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {

		final ItemStack s = this.inventory[index].copy();
		this.inventory[index] = ItemStack.EMPTY;
		this.setChanged();
		return s;
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		this.inventory[index] = stack;
		this.setChanged();
	}

	/**
	 * A custom method to write our inventory to an ItemStack's NBT compound
	 */

	// @Override
	public void save(ItemStack itemstack) {
		CompoundTag tagcompound = itemstack.getTag();

		if (tagcompound == null)
			tagcompound = new CompoundTag();

		tagcompound.putString("uniqueID", this.token);

		// Create a new NBT Tag List to store itemstacks as NBT Tags
		final ListTag items = new ListTag();

		for (int i = 0; i < this.getContainerSize(); ++i)
			// Only write stacks that contain items
			if (this.inventory[i] != null) {
				// Make a new NBT Tag Compound to write the itemstack and slot index to
				final CompoundTag item = new CompoundTag();
				item.putInt("iSlot", i);
				// Writes the itemstack in slot(i) to the Tag Compound we just made
				this.inventory[i].write(item);

				// add the tag compound to our tag list
				items.add(item);
			}
		// Add the TagList to the ItemStack's Tag Compound with the name "ItemInventory"
		tagcompound.put("ItemInventory", items);

		tagcompound.putInt("side", this.direction);
		tagcompound.putBoolean("doeject", this.doEject);
		tagcompound.putInt("mode", this.mode);

		itemstack.setTag(tagcompound);
	}

}
