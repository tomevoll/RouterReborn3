package com.tomevoll.routerreborn.items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ItemModuleProvider;
import com.tomevoll.routerreborn.gui.framework.ModularMenu;
import com.tomevoll.routerreborn.iface.IChestUpgrade;
import com.tomevoll.routerreborn.util.ItemNbt;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Base of the special chest upgrades.
 * <p>
 * Settings live on the upgrade stack: the flags in {@code minecraft:custom_data} via {@link ItemNbt} (same keys as
 * before: blacklist, ignoreMetadata, ignoreNBTdata, side) and the 9 filter/upgrade slots of the item GUI in
 * {@code minecraft:container} (decoded once by the game instead of on every filter check; the vanilla container
 * tooltip is hidden, {@link #addInfo} lists them). Items with a GUI implement it as one {@link GuiModule}
 * ({@link #createModule}).
 */
public abstract class ItemChestUpgradeBase extends Item implements IChestUpgrade, ItemModuleProvider {

	public static final int		SLOTS			= 9;
	public static final String	TAG_BLACKLIST	= "blacklist";
	public static final String	TAG_IGNORE_META	= "ignoreMetadata";
	public static final String	TAG_IGNORE_NBT	= "ignoreNBTdata";
	public static final String	TAG_SIDE		= "side";
	/** Side value meaning "the side the upgrade is installed on". */
	public static final int		DEFAULT_SIDE	= 6;

	public ItemChestUpgradeBase(Properties properties) {
		super(properties.stacksTo(1).component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.CONTAINER, true)));
	}

	// ---- stored settings -------------------------------------------------------------------------------------

	/** The 9 slots of the item's GUI (filter items / nested upgrades); never null, entries never null. */
	public static ItemStack[] getSlots(ItemStack stack) {
		final NonNullList<ItemStack> l = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(l);
		return l.toArray(new ItemStack[0]);
	}

	public static void setSlots(ItemStack stack, List<ItemStack> slots) {
		final ItemContainerContents c = ItemContainerContents.fromItems(slots);
		if (c.equals(ItemContainerContents.EMPTY))
			stack.remove(DataComponents.CONTAINER);
		else
			stack.set(DataComponents.CONTAINER, c);
	}

	protected static boolean getFlag(ItemStack stack, String key) {
		return ItemNbt.getOrEmpty(stack).getBooleanOr(key, false);
	}

	protected static void setFlag(ItemStack stack, String key, boolean value) {
		ItemNbt.update(stack, t -> t.putBoolean(key, value));
	}

	public boolean isBlackList(ItemStack myItemStack) {
		return getFlag(myItemStack, TAG_BLACKLIST);
	}

	public void setBlackList(boolean value, ItemStack myItemStack) {
		setFlag(myItemStack, TAG_BLACKLIST, value);
	}

	public boolean getUseMeta(ItemStack myItemStack) {
		return !getFlag(myItemStack, TAG_IGNORE_META);
	}

	public void setUseMeta(boolean value, ItemStack myItemStack) {
		setFlag(myItemStack, TAG_IGNORE_META, !value);
	}

	public boolean getUseNBT(ItemStack myItemStack) {
		return !getFlag(myItemStack, TAG_IGNORE_NBT);
	}

	public void setUseNBT(boolean value, ItemStack myItemStack) {
		setFlag(myItemStack, TAG_IGNORE_NBT, !value);
	}

	/**
	 * Does the filter stack match? "meta" is the damage value, "NBT" all other components (1.16 had damage in NBT
	 * too, the old exact match compared both).
	 */
	protected static boolean matches(ItemStack filter, ItemStack stack, boolean useNbt, boolean useMeta) {
		if (filter.getItem() != stack.getItem())
			return false;
		if (useNbt && useMeta)
			return ItemStack.isSameItemSameComponents(filter, stack);
		if (useNbt) {
			if (filter.getDamageValue() == stack.getDamageValue())
				return ItemStack.isSameItemSameComponents(filter, stack);
			final ItemStack tmp = stack.copy();
			tmp.setDamageValue(filter.getDamageValue());
			return ItemStack.isSameItemSameComponents(filter, tmp);
		}
		return !useMeta || filter.getDamageValue() == stack.getDamageValue();
	}

	// ---- GUI -------------------------------------------------------------------------------------------------

	protected abstract boolean hasGui();

	/** The GUI tab of this item (only called when {@link #hasGui()}). */
	protected @Nullable GuiModule createModule(ItemStack stack) {
		return null;
	}

	@Override
	public void addModules(List<GuiModule> modules, ItemStack stack, InteractionHand hand, Player player) {
		if (this.hasGui()) {
			final GuiModule m = this.createModule(stack);
			if (m != null)
				modules.add(m);
		}
	}

	@Override
	public InteractionResult use(Level world, Player player, InteractionHand hand) {
		if (!player.isShiftKeyDown() && this.hasGui()) {
			if (player instanceof ServerPlayer sp)
				ModularMenu.openForItem(sp, hand);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	// ---- tooltip ---------------------------------------------------------------------------------------------

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
		this.addInfo(stack, builder, "");
	}

	protected static boolean hasSettings(ItemStack item) {
		return ItemNbt.get(item) != null || item.has(DataComponents.CONTAINER);
	}

	public void addInfo(ItemStack item, Consumer<Component> lst, String space) {
		if (!hasSettings(item))
			return;
		final boolean adv = this instanceof ItemChestUpgradeItemFilterAdv;
		lst.accept(Component.literal(space + "Mode: " + (this.isBlackList(item) ? "blacklist" : "whitelist")));
		if (adv) {
			lst.accept(Component.literal(space + "NBT: " + (this.getUseNBT(item) ? "use" : "ignore")));
			lst.accept(Component.literal(space + "Meta: " + (this.getUseMeta(item) ? "use" : "ignore")));
		}
		lst.accept(Component.literal(space + "Filter:"));

		final List<ItemStack> filters = new ArrayList<>();
		for (final ItemStack stack : getSlots(item))
			if (!stack.isEmpty())
				if (stack.getItem() instanceof ItemChestUpgradeItemFilter)
					filters.add(stack);
				else
					lst.accept(Component.literal(space + "     " + stack.getHoverName().getString()));

		for (final ItemStack stack : filters) {
			lst.accept(Component.literal(space + "     " + stack.getHoverName().getString()));
			((ItemChestUpgradeItemFilter) stack.getItem()).addInfo(stack, lst, space + "      ");
		}
	}

	// ---- IChestUpgrade ---------------------------------------------------------------------------------------

	@Override
	public abstract void doUpgradeUpdate(Level world, int side, ItemStack[] upgrades, Container chest, ItemStack myStack, BlockEntity[] inv);

	@Override
	public abstract boolean isBlackListItemOK(ItemStack itemStack, ItemStack myStack);

	@Override
	public abstract boolean isFilter();

	@Override
	public abstract int isWhitelistItemOK(ItemStack itemStack, ItemStack myStack);

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return false;
	}
}
