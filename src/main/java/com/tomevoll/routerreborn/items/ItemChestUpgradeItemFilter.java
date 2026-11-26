package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiFilter;
import com.tomevoll.routerreborn.util.ChestUtil;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** White/blacklist filter for one chest side; the items in its 9 slots (exact match) are the list. */
public class ItemChestUpgradeItemFilter extends ItemChestUpgradeBase {

	public ItemChestUpgradeItemFilter(Properties properties) {
		super(properties);
	}

	@Override
	public void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv) {
	}

	@Override
	protected boolean hasGui() {
		return true;
	}

	@Override
	protected GuiModule createModule(ItemStack stack) {
		return new ItemGuiFilter(stack.copy());
	}

	/** Does an entry of this filter match the stack (uses the NBT/meta flags for the advanced filter)? */
	protected boolean listMatches(ItemStack entry, ItemStack itemStack, ItemStack myStack) {
		return matches(entry, itemStack, true, true);
	}

	private boolean anyMatch(ItemStack[] slots, ItemStack itemStack, ItemStack myStack) {
		for (final ItemStack stack : slots)
			if (!stack.isEmpty() && this.listMatches(stack, itemStack, myStack))
				return true;
		return false;
	}

	@Override
	public boolean isBlackListItemOK(ItemStack itemStack, ItemStack myStack) {
		if (!this.isBlackList(myStack))
			return true;
		if (itemStack.isEmpty())
			return false;
		final ItemStack[] slots = getSlots(myStack);
		// nested filters first
		if (!ChestUtil.checkBlackFilterInternal(itemStack, slots))
			return false;
		return !this.anyMatch(slots, itemStack, myStack);
	}

	@Override
	public int isWhitelistItemOK(ItemStack itemStack, ItemStack myStack) {
		if (this.isBlackList(myStack))
			return -1;
		if (itemStack.isEmpty())
			return 0;
		final ItemStack[] slots = getSlots(myStack);
		if (ChestUtil.checkWhiteFilterInternal(itemStack, slots) == 1)
			return 1;
		return this.anyMatch(slots, itemStack, myStack) ? 1 : 0;
	}

	@Override
	public boolean isFilter() {
		return true;
	}

	/**
	 * Old code returned a field of the shared Item instance (whatever stack was read last); there is no stack here,
	 * so this is always true. Nothing in the mod calls it.
	 */
	@Override
	public boolean isWhiteListMode() {
		return true;
	}
}
