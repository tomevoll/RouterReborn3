package com.tomevoll.routerreborn.gui.framework;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Implemented by an {@link net.minecraft.world.item.Item} that opens a modular GUI for the stack in the player's hand.
 * Open it with {@link ModularMenu#openForItem}.
 */
public interface ItemModuleProvider {
	void addModules(List<GuiModule> modules, ItemStack stack, InteractionHand hand, Player player);

	default Component getGuiTitle(ItemStack stack) {
		return stack.getHoverName();
	}
}
