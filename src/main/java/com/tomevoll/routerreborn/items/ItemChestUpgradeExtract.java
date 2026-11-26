package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.util.ChestUtil;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class ItemChestUpgradeExtract extends ItemChestUpgradeBase {

	public ItemChestUpgradeExtract(Properties properties) {
		super(properties);
		this.setName("item.routerreborn.itemextractchest");

	}

	@Override
	public void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv) {

		if (world.isClientSide || world.getLevelData().getGameTime() % 20 != 0)
			return;

		final BlockEntity tmpTile = inv[side]; // world.getBlockEntity(x, y, z);
		if (tmpTile != null && tmpTile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[side].getOpposite()).isPresent()) {
			final IItemHandler it = tmpTile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, Direction.values()[side].getOpposite()).orElse(null);
			if (it != null)
				ChestUtil.moveFromItemHandler(it, chest, upgrades);

		}
	}

	@Override
	protected boolean hasGui() {
		return false;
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

	@Override
	public boolean isWhiteListMode() {
		return false;
	}

	@Override
	public ItemGuiModuleBase registerScreen() {
		return null;
	}

	@Override
	public void setValue(int id, int value, ItemStack myStack, String senderModule) {
	}

}
