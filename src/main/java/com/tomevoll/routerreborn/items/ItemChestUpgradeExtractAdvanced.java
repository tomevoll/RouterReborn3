package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiAdvancedEject;
import com.tomevoll.routerreborn.iface.IChestUpgrade;
import com.tomevoll.routerreborn.util.ChestUtil;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class ItemChestUpgradeExtractAdvanced extends ItemChestUpgradeExtract {

	public int side = 6;

	public ItemChestUpgradeExtractAdvanced(Properties properties) {
		super(properties);
		this.setName("item.routerreborn.itemextractadvchest");
	}

	@Override
	public void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv) {

		if (world.isClientSide || world.getLevelData().getGameTime() % 20 != 0)
			return;

		final BlockEntity tmpTile = inv[side]; // world.getBlockEntity(x, y, z);
		this.readFromNBT(myStack.getTag());
		boolean hasFilter = false;

		for (final ItemStack itemStack : this.slots)
			if (!itemStack.isEmpty() && itemStack.getItem() instanceof IChestUpgrade)
				if (((IChestUpgrade) itemStack.getItem()).isFilter()) {
					hasFilter = true;
					break;
				}

		if (tmpTile != null && tmpTile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, this.direction == 6 ? Direction.values()[side].getOpposite() : Direction.values()[this.direction]).isPresent()) {
			final IItemHandler it = tmpTile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, this.direction == 6 ? Direction.values()[side].getOpposite() : Direction.values()[this.direction]).orElse(null);
			if (it != null)
				ChestUtil.moveFromItemHandler(it, chest, hasFilter ? this.slots : upgrades);

		}
	}

	public int getConnectingSide(ItemStack myItemStack) {
		this.readFromNBT(myItemStack.getTag());
		return this.direction;
	}

	@Override
	protected boolean hasGui() {
		return true;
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
	public void readFromNBT(CompoundTag compound) {
		super.readFromNBT(compound);
		if (compound == null)
			compound = new CompoundTag();

		if (compound.contains("side"))
			this.direction = compound.getInt("side");
		else
			this.direction = 6;

	}

	@Override
	public ItemGuiModuleBase registerScreen() {
		return new ItemGuiAdvancedEject();
	}

	public void setSide(int value, ItemStack myItemStack) {
		this.readFromNBT(myItemStack.getTag());
		this.direction = value;
		myItemStack.setTag(this.save());
	}

	@Override
	public void setValue(int id, int value, ItemStack myStack, String senderModule) {
		this.readFromNBT(myStack.getTag());
		if (id == 1)
			this.direction = value;
		myStack.setTag(this.save());

	}

}
