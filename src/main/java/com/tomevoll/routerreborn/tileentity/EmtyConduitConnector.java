package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractConduitConnector;

import java.util.List;
import net.minecraft.world.item.ItemStack;

public class EmtyConduitConnector extends AbstractConduitConnector {

	@Override
	public boolean checkFilter(ItemStack item) {
		return false;
	}

	@Override
	public int checkKeepStock(ItemStack item, List<ItemStack> itemsOrg) {
		return 0;
	}

	@Override
	public boolean getForced() {
		return false;
	}

	@Override
	public boolean getKeepStock() {
		return false;
	}

	@Override
	public ItemStack getSlot(int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public int getSlotCount() {
		return 0;
	}

	@Override
	public boolean getUseMeta() {
		return false;
	}

	@Override
	public boolean getUseOreDict() {
		return false;
	}

	@Override
	public boolean getWhiteList() {
		return false;
	}

	@Override
	public void setKeepStock(boolean isKeepStock) {
	}

	@Override
	public void setSlot(int slot, ItemStack stack) {
	}

	@Override
	public void setUseMeta(boolean useMeta) {
	}

	@Override
	public void setUseOreDict(boolean useOreDict) {
	}

	@Override
	public void setWhiteList(boolean whiteList) {
	}

}
