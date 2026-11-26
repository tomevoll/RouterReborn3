package com.tomevoll.routerreborn.util;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Bridge for the old {@code stack.getTag()/setTag()} code: item stacks no longer carry raw NBT, but the
 * {@code minecraft:custom_data} component can hold a CompoundTag. Use this for the mod's own item settings.
 * <p>
 * ItemStacks inside the tag need registry access to (de)serialize: use {@link #saveItems}/{@link #loadItems}.
 */
public final class ItemNbt {
	private ItemNbt() {
	}

	/** Copy of the stack's custom tag, or null if it has none (like the old getTag()). */
	public static @Nullable CompoundTag get(ItemStack stack) {
		final CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data == null || data.isEmpty() ? null : data.copyTag();
	}

	/** Copy of the custom tag, never null. */
	public static CompoundTag getOrEmpty(ItemStack stack) {
		final CompoundTag t = get(stack);
		return t == null ? new CompoundTag() : t;
	}

	public static void set(ItemStack stack, @Nullable CompoundTag tag) {
		if (tag == null || tag.isEmpty())
			stack.remove(DataComponents.CUSTOM_DATA);
		else
			CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
	}

	public static void update(ItemStack stack, Consumer<CompoundTag> edit) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, edit);
	}

	public static boolean has(ItemStack stack, String key) {
		final CompoundTag t = get(stack);
		return t != null && t.contains(key);
	}

	/** Write a slot list as a ListTag of {Slot:b, ...item} like the old ItemStackHelper format. */
	public static ListTag saveItems(NonNullList<ItemStack> items, HolderLookup.Provider registries) {
		final ListTag list = new ListTag();
		final RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
		for (int i = 0; i < items.size(); i++) {
			final ItemStack s = items.get(i);
			if (s.isEmpty())
				continue;
			final int slot = i;
			ItemStack.CODEC.encodeStart(ops, s).result().ifPresent(t -> {
				if (t instanceof CompoundTag ct) {
					ct.putInt("Slot", slot);
					list.add(ct);
				}
			});
		}
		return list;
	}

	public static void loadItems(@Nullable ListTag list, NonNullList<ItemStack> items, HolderLookup.Provider registries) {
		for (int i = 0; i < items.size(); i++)
			items.set(i, ItemStack.EMPTY);
		if (list == null)
			return;
		final RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
		for (final Tag t : list)
			if (t instanceof CompoundTag ct) {
				final int slot = ct.getIntOr("Slot", -1);
				if (slot >= 0 && slot < items.size())
					ItemStack.CODEC.parse(ops, ct).result().ifPresent(s -> items.set(slot, s));
			}
	}
}
