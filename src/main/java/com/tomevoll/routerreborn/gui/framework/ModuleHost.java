package com.tomevoll.routerreborn.gui.framework;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Anything that can open a modular GUI: usually a block entity, or an item via {@link ItemModuleHost}.
 * <p>
 * To give a block a GUI: implement this on its block entity, add modules in {@link #addModules}, and call
 * {@link ModularMenu#open} from the block's use method. Nothing else needs registering.
 */
public interface ModuleHost {

	/**
	 * Add the tabs for this GUI. Called on both server and client with the same arguments, so the list must only
	 * depend on state that is synced to the client (the server's list wins if they ever differ).
	 *
	 * @param side the face the player opened the GUI from, or null for the block's main GUI
	 */
	void addModules(List<GuiModule> modules, @Nullable Direction side, Player player);

	default Component getGuiTitle() {
		return Component.empty();
	}

	/** Whether the player may keep the GUI open (distance checks etc). */
	boolean stillValid(Player player);

	/** A removable module's uninstall button was pressed (server side). */
	default void removeModule(GuiModule module, @Nullable Direction side, Player player) {
	}

	/** Called on the server when the menu opens / closes. */
	default void onGuiOpened(Player player, @Nullable Direction side) {
	}

	default void onGuiClosed(Player player, @Nullable Direction side) {
	}
}
