package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiFilter;
import com.tomevoll.routerreborn.util.ChestUtil;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;

public class ItemChestUpgradeItemFilter extends ItemChestUpgradeBase {

	private final int BLACKLIST_VALUE = 3;

	public ItemChestUpgradeItemFilter(Properties properties) {
		super(properties);
		this.setName("item.routerreborn.itemfilterchest");

	}

	@Override
	public void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv) {
	}

	@Override
	protected boolean hasGui() {
		return true;
	}

	@Override
	public boolean isBlackListItemOK(ItemStack itemStack, ItemStack myStack) {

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
					if (stack.getItem() == itemStack.getItem())
						if (this instanceof ItemChestUpgradeItemFilterAdv) {
							boolean nbt = true;
							if (!this.ignoreNBTdata)
								nbt = ItemStack.tagMatches(stack, itemStack);
							boolean dmg = true;
							if (!this.ignoreMetadata)
								dmg = stack.getDamageValue() == itemStack.getDamageValue();

							if (nbt == true && dmg == true)
								return false;
						} else if (ItemStack.tagMatches(stack, itemStack) && stack.getDamageValue() == itemStack.getDamageValue() && stack.getItem() == itemStack.getItem())
							return false;
			}

		return true;
	}

	@Override
	public boolean isFilter() {
		return true;
	}

	@Override
	public int isWhitelistItemOK(ItemStack itemStack, ItemStack myStack) {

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
					if (stack.getItem() == itemStack.getItem())
						if (this instanceof ItemChestUpgradeItemFilterAdv) {
							boolean nbt = true;
							if (!this.ignoreNBTdata)
								nbt = ItemStack.tagMatches(stack, itemStack);
							boolean dmg = true;
							if (!this.ignoreMetadata)
								dmg = stack.getDamageValue() == itemStack.getDamageValue();

							if (nbt == true && dmg == true)
								return 1;

						} else if (ItemStack.tagMatches(stack, itemStack) && stack.getDamageValue() == itemStack.getDamageValue() && stack.getItem() == itemStack.getItem())
							return 1;
			}

		return 0;

	}

	@Override
	public boolean isWhiteListMode() {
		return !this.blacklist;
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
			case BLACKLIST_VALUE:
				this.blacklist = value == 1;
				break;
			default:
				break;
			}
			myStack.setTag(this.save());
		}
	}

}
