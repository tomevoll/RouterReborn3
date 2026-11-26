package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.util.ChestUtil;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

/** Pushes items from the chest into the inventory on the upgrade's side (once a second). */
public class ItemChestUpgradeEject extends ItemChestUpgradeBase {

	public ItemChestUpgradeEject(Properties properties) {
		super(properties);
	}

	/** Item handler of the neighbour on {@code side}, accessed from {@code face} (null = the facing side). */
	protected static IItemHandler getHandler(BlockEntity[] inv, int side, Direction face) {
		final BlockEntity tile = inv[side];
		return tile == null ? null : tile.getCapability(ForgeCapabilities.ITEM_HANDLER, face).orElse(null);
	}

	/** Move items between chest and neighbour; true = push into the neighbour. */
	protected boolean push() {
		return true;
	}

	protected void transfer(Container chest, IItemHandler it, ItemStack[] filters) {
		if (this.push())
			ChestUtil.moveToItemHandler(chest, it, filters);
		else
			ChestUtil.moveFromItemHandler(it, chest, filters);
	}

	@Override
	public void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv) {
		if (world.isClientSide() || world.getGameTime() % 20 != 0)
			return;
		final IItemHandler it = getHandler(inv, side, Direction.from3DDataValue(side).getOpposite());
		if (it != null)
			this.transfer(chest, it, upgrades);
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
}
