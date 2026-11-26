package com.tomevoll.routerreborn.gui.block.modules;

import net.minecraft.world.item.ItemStack;

public interface IInOutSideTile {
	int getInOutMode();

	int getInOutSide();

	int getInOutSlot();

	ItemStack getInOutSlotStack();

	boolean getIsSlotMode();

	void setInOutMode(int mode);

	void setInOutSide(int side);

	void setInOutSlot(int s);

	void setInOutSlotStack(ItemStack stack);

	void setIsSlotMode(boolean slotMode);
}
