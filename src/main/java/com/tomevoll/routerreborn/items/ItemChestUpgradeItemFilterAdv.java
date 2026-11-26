package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiAdvancedFilter;

import net.minecraft.world.item.ItemStack;

public class ItemChestUpgradeItemFilterAdv extends ItemChestUpgradeItemFilter {

	private final int	BLACKLIST_VALUE	= 3;
	private final int	DAMAGE_VALUE	= 2;
	private final int	NBT_VALUE		= 1;

	public ItemChestUpgradeItemFilterAdv(Properties properties) {
		super(properties);
		this.setName("item.routerreborn.itemfilteradvchest");
	}

	@Override
	public ItemGuiModuleBase registerScreen() {
		return new ItemGuiAdvancedFilter();
	}

	@Override
	public void setValue(int id, int value, ItemStack myStack, String senderModule) {

		if (senderModule.equalsIgnoreCase("filter")) {
			this.readFromNBT(myStack.getTag());
			switch (id) {
			case NBT_VALUE:
				this.ignoreNBTdata = value == 1;
				break;
			case DAMAGE_VALUE:
				this.ignoreMetadata = value == 1;
				break;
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
