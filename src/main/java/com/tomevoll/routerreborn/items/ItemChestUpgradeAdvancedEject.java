package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiAdvancedEject;
import com.tomevoll.routerreborn.iface.IChestUpgrade;
import com.tomevoll.routerreborn.util.ItemNbt;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;

/**
 * Eject with a GUI: choose which face of the neighbour to insert into, and filter upgrades placed in its own 9 slots
 * replace the chest side's filters.
 */
public class ItemChestUpgradeAdvancedEject extends ItemChestUpgradeEject {

	public ItemChestUpgradeAdvancedEject(Properties properties) {
		super(properties);
	}

	/** 0..5 = Direction index of the neighbour's face, 6 = default (the face touching the chest). */
	public int getConnectingSide(ItemStack myItemStack) {
		return ItemNbt.getOrEmpty(myItemStack).getIntOr(TAG_SIDE, DEFAULT_SIDE);
	}

	public void setSide(int value, ItemStack myItemStack) {
		ItemNbt.update(myItemStack, t -> t.putInt(TAG_SIDE, value));
	}

	@Override
	public void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv) {
		if (world.isClientSide() || world.getGameTime() % 20 != 0)
			return;

		final ItemStack[] slots = getSlots(myStack);
		boolean hasFilter = false;
		for (final ItemStack itemStack : slots)
			if (itemStack.getItem() instanceof IChestUpgrade u && u.isFilter()) {
				hasFilter = true;
				break;
			}

		final int dir = this.getConnectingSide(myStack);
		final Direction face = dir >= 0 && dir < 6 ? Direction.from3DDataValue(dir) : Direction.from3DDataValue(side).getOpposite();
		final IItemHandler it = getHandler(inv, side, face);
		if (it != null)
			this.transfer(chest, it, hasFilter ? slots : upgrades);
	}

	@Override
	protected boolean hasGui() {
		return true;
	}

	@Override
	protected GuiModule createModule(ItemStack stack) {
		return new ItemGuiAdvancedEject(stack.copy());
	}
}
