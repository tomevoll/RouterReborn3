package com.tomevoll.routerreborn.gui.framework;

import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Passed to {@link GuiModule#setup}: everything a module can add to the menu.
 * Slot coordinates are relative to the GUI's top-left corner, like vanilla.
 */
public final class ModuleSetup {
	private final ModularMenu	menu;
	private final GuiModule		module;

	ModuleSetup(ModularMenu menu, GuiModule module) {
		this.menu = menu;
		this.module = module;
	}

	public Player player() {
		return this.menu.player();
	}

	/** The block entity (or {@link ItemModuleHost}) that opened this GUI. */
	public ModuleHost host() {
		return this.menu.getHost();
	}

	public boolean isClientSide() {
		return this.menu.player().level().isClientSide();
	}

	// ---- slots ----------------------------------------------------------------------------------------------

	/** A normal slot backed by a vanilla {@link Container}. */
	public ModuleSlot slot(Container container, int index, int x, int y) {
		return this.add(new ModuleSlot(container, index, x, y));
	}

	/** A slot items can only be taken from (furnace output style). */
	public ModuleSlot outputSlot(Container container, int index, int x, int y) {
		return this.add(new ModuleSlot(container, index, x, y).outputOnly());
	}

	/** A slot that only accepts stacks matching the filter. */
	public ModuleSlot filteredSlot(Container container, int index, int x, int y, Predicate<ItemStack> filter) {
		return this.add(new ModuleSlot(container, index, x, y).filter(filter));
	}

	/** Add a custom slot subclass. */
	public <S extends ModuleSlot> S add(S slot) {
		slot.module = this.module;
		this.menu.addModuleSlot(this.module, slot);
		return slot;
	}

	public void hidePlayerInventory() {
		this.module.showPlayerInventory = false;
	}

	public void disableShiftClick() {
		this.module.allowShiftClick = false;
	}

	// ---- synced values --------------------------------------------------------------------------------------

	public <T> Synced<T> sync(StreamCodec<? super RegistryFriendlyByteBuf, T> codec, Supplier<T> getter, @Nullable Consumer<T> setter, T initial,
			@Nullable BiPredicate<T, T> equality) {
		final Synced<T> s = new Synced<>(codec, getter, setter, initial, equality);
		s.owner = this.module;
		s.key = this.module.synced.size();
		s.clientSide = this.isClientSide();
		this.module.synced.add(s);
		return s;
	}

	public Synced<Integer> syncInt(IntSupplier getter, @Nullable IntConsumer setter) {
		return this.sync(ByteBufCodecs.VAR_INT, getter::getAsInt, setter == null ? null : setter::accept, 0, null);
	}

	public Synced<Integer> syncInt(IntSupplier getter) {
		return this.syncInt(getter, null);
	}

	public Synced<Long> syncLong(Supplier<Long> getter) {
		return this.sync(ByteBufCodecs.VAR_LONG, getter, null, 0L, null);
	}

	public Synced<Boolean> syncBool(Supplier<Boolean> getter, @Nullable Consumer<Boolean> setter) {
		return this.sync(ByteBufCodecs.BOOL, getter, setter, false, null);
	}

	public Synced<String> syncString(Supplier<String> getter, @Nullable Consumer<String> setter) {
		return this.sync(ByteBufCodecs.STRING_UTF8, getter, setter, "", null);
	}

	public Synced<ItemStack> syncStack(Supplier<ItemStack> getter, @Nullable Consumer<ItemStack> setter) {
		return this.sync(ItemStack.OPTIONAL_STREAM_CODEC, getter, setter, ItemStack.EMPTY, ItemStack::matches);
	}
}
