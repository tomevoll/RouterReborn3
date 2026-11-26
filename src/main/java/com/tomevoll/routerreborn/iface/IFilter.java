package com.tomevoll.routerreborn.iface;

import java.util.List;
import net.minecraft.world.item.ItemStack;

public interface IFilter {

	boolean checkFilter(ItemStack item);

	int checkKeepStock(ItemStack item, List<ItemStack> itemsOrg);

	boolean getKeepStock();

	ItemStack getSlot(int index);

	int getSlotCount();

	boolean getUseMeta();

	boolean getUseOreDict();

	boolean getWhiteList();

	void setKeepStock(boolean isKeepStock);

	void setSlot(int slot, ItemStack stack);

	void setUseMeta(boolean useMeta);

	void setUseOreDict(boolean useOreDict);

	void setWhiteList(boolean whiteList);

}
