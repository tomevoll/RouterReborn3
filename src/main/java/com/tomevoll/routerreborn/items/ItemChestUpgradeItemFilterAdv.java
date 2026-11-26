package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiAdvancedFilter;

import net.minecraft.world.item.ItemStack;

/** Item filter that can ignore damage ("meta") and/or other components ("NBT"). */
public class ItemChestUpgradeItemFilterAdv extends ItemChestUpgradeItemFilter {

	public ItemChestUpgradeItemFilterAdv(Properties properties) {
		super(properties);
	}

	@Override
	protected boolean listMatches(ItemStack entry, ItemStack itemStack, ItemStack myStack) {
		return matches(entry, itemStack, this.getUseNBT(myStack), this.getUseMeta(myStack));
	}

	@Override
	protected GuiModule createModule(ItemStack stack) {
		return new ItemGuiAdvancedFilter(stack.copy());
	}
}
