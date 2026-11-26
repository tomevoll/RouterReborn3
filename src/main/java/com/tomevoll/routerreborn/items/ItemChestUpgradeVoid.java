package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiFilter;
import com.tomevoll.routerreborn.util.ChestUtil;

import java.util.List;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.Constants;

public class ItemChestUpgradeVoid extends ItemChestUpgradeBase {

	public ItemChestUpgradeVoid(Properties properties) {
		super(properties);
		this.setName("item.routerreborn.itemvoidchest");
	}

	@Override
	public void addInfo(ItemStack item, Level worldIn, List<Component> lst, TooltipFlag flagIn, String space) {
		CompoundTag tag = null;
		if (item.getTag() != null) {
			tag = item.getTag();
			ItemStack[]	slots2		= null;
			boolean		blacklist2	= false;
			if (tag != null) {

				slots2 = new ItemStack[9];
				for (int i = 0; i < 9; i++)
					slots2[i] = ItemStack.EMPTY;

				blacklist2 = tag.getBoolean("blacklist");
				// ignoreMetadata2 = tag.getBoolean("ignoreMetadata");
				// ignoreNBTdata2 = tag.getBoolean("ignoreNBTdata");
				// Gets the custom taglist we wrote to this compound, if any
				// 1.7.2 change to compound.getTagList("ItemInventory", Constants.NBT.TAG_COMPOUND);
				final ListTag items = tag.getList("ItemInventory", Constants.NBT.TAG_COMPOUND);

				for (final Object item3 : items) {
					// 1.7.2 change to items.getCompoundTagAt(i)
					final CompoundTag	item2	= (CompoundTag) item3;
					final int			slot	= item2.getInt("iSlot");

					// Just double-checking that the saved slot index is within our inventory array bounds
					if (slot >= 0 && slot < slots2.length)
						slots2[slot] = ItemStack.read(item2);
				}

				lst.add(new TranslatableComponent(space + "Mode: " + (blacklist2 == true ? "blacklist" : "whitelist")));
				// lst.add("NBT: " + (ignoreNBTdata2 == true? "ignore":"use"));
				// lst.add("Meta: " + (ignoreMetadata2 == true? "ignore":"use"));

				lst.add(new TranslatableComponent(space + "Void:"));

				if (slots2 != null)
					for (final ItemStack stack : slots2)
						if (!stack.isEmpty())
							if (stack.getItem() instanceof ItemChestUpgradeItemFilter) {
								lst.add(new TranslatableComponent(space + "     " + stack.getDisplayName().getString()));
								((ItemChestUpgradeItemFilter) stack.getItem()).addInfo(stack, worldIn, lst, flagIn, space + "      ");
							} else if (stack.getItem() instanceof ItemChestUpgradeVoid) {
								lst.add(new TranslatableComponent(space + "     " + stack.getDisplayName().getString()));
								((ItemChestUpgradeVoid) stack.getItem()).addInfo(stack, worldIn, lst, flagIn, space + "      ");
							} else
								lst.add(new TranslatableComponent(space + "     " + stack.getDisplayName().getString()));

			}
		}
		// return lst;
	}

	@Override
	public void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv) {

		if (world.isClientSide || world.getLevelData().getGameTime() % 40 != 0)
			return;

		this.readFromNBT(myStack.getTag());
		for (int i = 0; i < chest.getContainerSize(); i++) {
			final ItemStack stack = chest.getItem(i);
			if (stack != null)
				if (this.blacklist) {
					if (this.isBlackItemOK2(stack, myStack))
						chest.removeItemNoUpdate(i);
				} else if (this.isWhitelistItemOK2(stack, myStack) == 1)
					chest.removeItemNoUpdate(i);
		}
	}

	@Override
	protected boolean hasGui() {
		return true;
	}

	public boolean isBlackItemOK2(ItemStack itemStack, ItemStack myStack) {

		this.readFromNBT(myStack.getTag());

		if (!this.blacklist)
			return true;

		if (itemStack.isEmpty())
			return false;
		final boolean res = ChestUtil.checkBlackFilterInternal(itemStack, this.slots.clone());

		if (!res)
			return res;

		this.readFromNBT(myStack.getTag());
		if (this.slots.length == 0)
			return true;
		for (final ItemStack stack : this.slots)
			if (!stack.isEmpty()) {
				final Item t = stack.getItem();
				if (t != null)
					if (ItemStack.tagMatches(stack, itemStack) && stack.getDamageValue() == itemStack.getDamageValue() && stack.getItem() == itemStack.getItem())
						return false;
			}

		return true;

		// return true;
	}

	@Override
	public boolean isBlackListItemOK(ItemStack itemStack, ItemStack myStack) {
		return true;
	}

	@Override
	public boolean isFilter() {
		return false;
	}

	@Override
	public int isWhitelistItemOK(ItemStack itemStack, ItemStack myStack) {
		return -1;
	}

	public int isWhitelistItemOK2(ItemStack itemStack, ItemStack myStack) {

		this.readFromNBT(myStack.getTag());

		if (this.blacklist)
			return -1;

		if (itemStack.isEmpty())
			return 0;
		final int res = ChestUtil.checkWhiteFilterInternal(itemStack, this.slots.clone());

		if (res == 1)
			return 1;
		this.readFromNBT(myStack.getTag());
		if (this.slots.length == 0)
			return 0;
		for (final ItemStack stack : this.slots)
			if (!stack.isEmpty()) {
				final Item t = stack.getItem();
				if (t != null)
					if (ItemStack.tagMatches(stack, itemStack) && stack.getDamageValue() == itemStack.getDamageValue() && stack.getItem() == itemStack.getItem())
						return 1;
			}

		return 0;
	}

	@Override
	public boolean isWhiteListMode() {
		return false;
	}

	@Override
	public ItemGuiModuleBase registerScreen() {
		return new ItemGuiFilter();
	}

	@Override
	public void setValue(int id, int value, ItemStack myStack, String senderModule) {
		if (senderModule.equalsIgnoreCase("filter")) {
			this.readFromNBT(myStack.getTag());

			switch (id) {
			case 3:
				this.blacklist = value == 1;
				break;
			default:
				break;
			}
			myStack.setTag(this.save());
		}

	}

}
