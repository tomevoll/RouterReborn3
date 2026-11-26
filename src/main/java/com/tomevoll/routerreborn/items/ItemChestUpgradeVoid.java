package com.tomevoll.routerreborn.items;

import java.util.function.Consumer;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.item.modules.ItemGuiFilter;
import com.tomevoll.routerreborn.util.ChestUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Deletes chest contents every 2 seconds: in whitelist mode the listed items, in blacklist mode everything not listed.
 */
public class ItemChestUpgradeVoid extends ItemChestUpgradeBase {

	public ItemChestUpgradeVoid(Properties properties) {
		super(properties);
	}

	@Override
	public void addInfo(ItemStack item, Consumer<Component> lst, String space) {
		if (!hasSettings(item))
			return;
		lst.accept(Component.literal(space + "Mode: " + (this.isBlackList(item) ? "blacklist" : "whitelist")));
		lst.accept(Component.literal(space + "Void:"));
		for (final ItemStack stack : getSlots(item))
			if (!stack.isEmpty()) {
				lst.accept(Component.literal(space + "     " + stack.getHoverName().getString()));
				if (stack.getItem() instanceof ItemChestUpgradeItemFilter f)
					f.addInfo(stack, lst, space + "      ");
				else if (stack.getItem() instanceof ItemChestUpgradeVoid v)
					v.addInfo(stack, lst, space + "      ");
			}
	}

	@Override
	public void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv) {
		if (world.isClientSide() || world.getGameTime() % 40 != 0)
			return;

		final boolean blacklist = this.isBlackList(myStack);
		final ItemStack[] slots = getSlots(myStack);
		boolean changed = false;
		for (int i = 0; i < chest.getContainerSize(); i++) {
			final ItemStack stack = chest.getItem(i);
			if (stack.isEmpty())
				continue;
			if (blacklist ? isBlackItemOK2(stack, slots) : isWhitelistItemOK2(stack, slots) == 1) {
				chest.removeItemNoUpdate(i);
				changed = true;
			}
		}
		if (changed)
			chest.setChanged();
	}

	private static boolean anyMatch(ItemStack[] slots, ItemStack itemStack) {
		for (final ItemStack stack : slots)
			if (!stack.isEmpty() && matches(stack, itemStack, true, true))
				return true;
		return false;
	}

	/** Blacklist mode: true = not listed (gets voided). */
	private static boolean isBlackItemOK2(ItemStack itemStack, ItemStack[] slots) {
		if (!ChestUtil.checkBlackFilterInternal(itemStack, slots))
			return false;
		return !anyMatch(slots, itemStack);
	}

	/** Whitelist mode: 1 = listed (gets voided). */
	private static int isWhitelistItemOK2(ItemStack itemStack, ItemStack[] slots) {
		if (ChestUtil.checkWhiteFilterInternal(itemStack, slots) == 1)
			return 1;
		return anyMatch(slots, itemStack) ? 1 : 0;
	}

	@Override
	protected boolean hasGui() {
		return true;
	}

	@Override
	protected GuiModule createModule(ItemStack stack) {
		return new ItemGuiFilter(stack.copy());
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
