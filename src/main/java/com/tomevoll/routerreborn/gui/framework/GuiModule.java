package com.tomevoll.routerreborn.gui.framework;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * One tab of a modular GUI.
 * <p>
 * A module is a single class used on both sides. The block entity (a {@link ModuleHost}) creates its modules in
 * {@link ModuleHost#addModules}; the framework then calls {@link #setup(ModuleSetup)} on both server and client, which
 * is where a module adds its slots and declares the values it wants synced. Drawing and widgets live in a small
 * client-only {@link ModuleView} returned by {@link #createView()}; modules that only show slots don't need one.
 *
 * <pre>
 * public class RedstoneModule extends GuiModule {
 *     Synced&lt;Integer&gt; mode;
 *     public RedstoneModule(IGuiRedstoneTile tile, Direction side) {
 *         super("redstone", new ItemStack(Items.REDSTONE), side);
 *         this.tile = tile;
 *     }
 *     protected void setup(ModuleSetup s) {
 *         s.hidePlayerInventory();
 *         mode = s.syncInt(() -> tile.getRedstoneMode(side), v -> tile.setRedstoneMode(v, side));
 *     }
 *     public ModuleView createView() { return new RedstoneView(this); }
 * }
 * </pre>
 */
public abstract class GuiModule {
	private final String			id;
	private final ItemStack			icon;
	protected final @Nullable Direction	side;
	private Component				title;
	private boolean					removable;

	// filled in by the framework
	ModularMenu						menu;
	int								index;
	boolean							showPlayerInventory	= true;
	boolean							allowShiftClick		= true;
	final List<Synced<?>>			synced				= new ArrayList<>();
	final List<ModuleSlot>			slots				= new ArrayList<>();

	protected GuiModule(String id, ItemStack icon, @Nullable Direction side) {
		this.id = id;
		this.icon = icon;
		this.side = side;
		this.title = Component.translatable("gui.routerreborn.module." + id);
	}

	/** Called once on each side when the menu opens: add slots and synced values here. */
	protected abstract void setup(ModuleSetup setup);

	/**
	 * Server side: a button or other control in the view called {@link #sendAction(int, int, String)}.
	 */
	protected void onAction(int action, int value, String text, ServerPlayer player) {
	}

	/** Server side, called every tick while the menu is open (after synced values are sent). */
	protected void serverTick(ServerPlayer player) {
	}

	/** The client-side view; the default draws nothing but the slot frames. */
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new ModuleView(this);
	}

	/** Client side: ask the server to run {@link #onAction}. */
	public void sendAction(int action, int value, String text) {
		this.menu.sendActionToServer(this, action, value, text);
	}

	public void sendAction(int action, int value) {
		this.sendAction(action, value, "");
	}

	public String getId() {
		return this.id;
	}

	public ItemStack getIcon() {
		return this.icon;
	}

	public Component getTitle() {
		return this.title;
	}

	public GuiModule setTitle(Component title) {
		this.title = title;
		return this;
	}

	public @Nullable Direction getSide() {
		return this.side;
	}

	/** Removable modules get a small "uninstall" button; the host's {@link ModuleHost#removeModule} is called. */
	public GuiModule setRemovable(boolean removable) {
		this.removable = removable;
		return this;
	}

	public boolean isRemovable() {
		return this.removable;
	}

	public boolean showsPlayerInventory() {
		return this.showPlayerInventory;
	}

	public ModularMenu menu() {
		return this.menu;
	}

	public List<ModuleSlot> getSlots() {
		return this.slots;
	}

	public boolean isActive() {
		return this.menu != null && this.menu.getActiveModule() == this;
	}
}
