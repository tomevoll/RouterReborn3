package com.tomevoll.routerreborn.gui.framework;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** {@link ModuleHost} for a GUI opened from the item in a player's hand. */
public final class ItemModuleHost implements ModuleHost {
	private final Player			player;
	private final InteractionHand	hand;
	private final Item				item;

	public ItemModuleHost(Player player, InteractionHand hand) {
		this.player = player;
		this.hand = hand;
		this.item = player.getItemInHand(hand).getItem();
	}

	public ItemStack getStack() {
		return this.player.getItemInHand(this.hand);
	}

	public InteractionHand getHand() {
		return this.hand;
	}

	@Override
	public void addModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		if (this.item instanceof ItemModuleProvider p)
			p.addModules(modules, this.getStack(), this.hand, player);
	}

	@Override
	public Component getGuiTitle() {
		return this.item instanceof ItemModuleProvider p ? p.getGuiTitle(this.getStack()) : this.getStack().getHoverName();
	}

	@Override
	public boolean stillValid(Player player) {
		return this.getStack().getItem() == this.item;
	}
}
