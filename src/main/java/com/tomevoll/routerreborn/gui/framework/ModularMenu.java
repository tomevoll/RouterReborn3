package com.tomevoll.routerreborn.gui.framework;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.network.ModuleActionPacket;
import com.tomevoll.routerreborn.network.ModuleSyncPacket;
import com.tomevoll.routerreborn.network.NetworkHandler;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The single menu type behind every modular GUI. Holds the player inventory (shared by all tabs) plus the slots of
 * each module; only the active tab's slots are usable.
 */
public class ModularMenu extends AbstractContainerMenu {
	public static final int		PLAYER_INV_X	= 8;
	public static final int		PLAYER_INV_Y	= 87;
	public static final int		HOTBAR_Y		= 143;

	private static final byte	LOC_BLOCK		= 0;
	private static final byte	LOC_HAND		= 1;

	private final Player		player;
	private final ModuleHost	host;
	private final @Nullable Direction	side;
	private final List<GuiModule>	modules		= new ArrayList<>();
	private final List<ModuleSlot>	playerSlots	= new ArrayList<>();
	private int					activeModule;
	private final @Nullable BlockPos	pos;
	private int					lockedSlot		= -1;

	// ---- opening ----------------------------------------------------------------------------------------------

	/** Open the GUI of a block entity that implements {@link ModuleHost}. */
	public static void open(ServerPlayer player, BlockEntity be, @Nullable Direction side) {
		if (!(be instanceof ModuleHost host))
			return;
		final BlockPos pos = be.getBlockPos();
		final List<String> ids = moduleIds(host, side, player);
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> new ModularMenu(id, inv, host, side, pos, null, ids), host.getGuiTitle()), buf -> {
			buf.writeByte(LOC_BLOCK);
			buf.writeBlockPos(pos);
			buf.writeByte(side == null ? -1 : side.ordinal());
			writeIds(buf, ids);
		});
		host.onGuiOpened(player, side);
	}

	/** Open the GUI of the item in the player's hand (the item must implement {@link ItemModuleProvider}). */
	public static void openForItem(ServerPlayer player, InteractionHand hand) {
		final ItemModuleHost host = new ItemModuleHost(player, hand);
		final List<String> ids = moduleIds(host, null, player);
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> new ModularMenu(id, inv, host, null, null, hand, ids), host.getGuiTitle()), buf -> {
			buf.writeByte(LOC_HAND);
			buf.writeByte(hand.ordinal());
			writeIds(buf, ids);
		});
	}

	/** Client-side factory used by the registered menu type. */
	public static ModularMenu fromNetwork(int id, Inventory inv, FriendlyByteBuf buf) {
		final Player player = inv.player;
		final byte type = buf.readByte();
		ModuleHost host;
		Direction side = null;
		BlockPos pos = null;
		InteractionHand hand = null;
		if (type == LOC_HAND) {
			hand = InteractionHand.values()[buf.readByte()];
			host = new ItemModuleHost(player, hand);
		} else {
			pos = buf.readBlockPos();
			final int s = buf.readByte();
			side = s >= 0 ? Direction.values()[s] : null;
			final BlockEntity be = player.level().getBlockEntity(pos);
			host = be instanceof ModuleHost h ? h : EmptyHost.INSTANCE;
		}
		final List<String> ids = readIds(buf);
		return new ModularMenu(id, inv, host, side, pos, hand, ids);
	}

	private static List<String> moduleIds(ModuleHost host, @Nullable Direction side, Player player) {
		final List<GuiModule> l = new ArrayList<>();
		host.addModules(l, side, player);
		final List<String> ids = new ArrayList<>();
		for (final GuiModule m : l)
			ids.add(m.getId());
		return ids;
	}

	private static void writeIds(FriendlyByteBuf buf, List<String> ids) {
		buf.writeVarInt(ids.size());
		for (final String s : ids)
			buf.writeUtf(s);
	}

	private static List<String> readIds(FriendlyByteBuf buf) {
		final int n = buf.readVarInt();
		final List<String> ids = new ArrayList<>(n);
		for (int i = 0; i < n; i++)
			ids.add(buf.readUtf());
		return ids;
	}

	// ---- construction -----------------------------------------------------------------------------------------

	protected ModularMenu(int id, Inventory inv, ModuleHost host, @Nullable Direction side, @Nullable BlockPos pos, @Nullable InteractionHand hand, List<String> serverIds) {
		super(ModBlocks.MODULAR_MENU.get(), id);
		this.player = inv.player;
		this.host = host;
		this.side = side;
		this.pos = pos;
		if (hand == InteractionHand.MAIN_HAND)
			this.lockedSlot = inv.getSelectedSlot();

		// player inventory first so its slot indices are stable (0..35)
		for (int row = 0; row < 3; ++row)
			for (int col = 0; col < 9; ++col)
				this.addPlayerSlot(inv, col + row * 9 + 9, PLAYER_INV_X + col * 18, PLAYER_INV_Y + row * 18);
		for (int col = 0; col < 9; ++col)
			this.addPlayerSlot(inv, col, PLAYER_INV_X + col * 18, HOTBAR_Y);

		// modules: build the host's list, keep the server's ids/order
		final List<GuiModule> built = new ArrayList<>();
		host.addModules(built, side, this.player);
		for (final String sid : serverIds)
			for (final GuiModule m : built)
				if (m.getId().equals(sid) && !this.modules.contains(m)) {
					this.modules.add(m);
					break;
				}
		for (int i = 0; i < this.modules.size(); i++) {
			final GuiModule m = this.modules.get(i);
			m.menu = this;
			m.index = i;
			m.setup(new ModuleSetup(this, m));
		}
	}

	private void addPlayerSlot(Inventory inv, int index, int x, int y) {
		final int slotIndex = index;
		final ModuleSlot s = new ModuleSlot(inv, index, x, y) {
			@Override
			public boolean mayPickup(Player p) {
				return slotIndex != ModularMenu.this.lockedSlot && super.mayPickup(p);
			}
		};
		s.playerSlot = true;
		s.menu = this;
		this.playerSlots.add(s);
		this.addSlot(s);
	}

	void addModuleSlot(GuiModule module, ModuleSlot slot) {
		slot.menu = this;
		module.slots.add(slot);
		this.addSlot(slot);
	}

	// ---- accessors --------------------------------------------------------------------------------------------

	public Player player() {
		return this.player;
	}

	public ModuleHost getHost() {
		return this.host;
	}

	public @Nullable Direction getSide() {
		return this.side;
	}

	public @Nullable BlockPos getPos() {
		return this.pos;
	}

	public List<GuiModule> getModules() {
		return this.modules;
	}

	public @Nullable GuiModule getActiveModule() {
		return this.modules.isEmpty() ? null : this.modules.get(Math.min(this.activeModule, this.modules.size() - 1));
	}

	public int getActiveIndex() {
		return this.activeModule;
	}

	public boolean isPlayerInventoryShown() {
		final GuiModule m = this.getActiveModule();
		return m == null || m.showPlayerInventory;
	}

	/** Client: switch tab (also tells the server so shift-click goes to the right slots). */
	public void setActiveModule(int index) {
		if (index < 0 || index >= this.modules.size())
			return;
		this.activeModule = index;
		if (this.player.level().isClientSide())
			NetworkHandler.sendToServer(new ModuleActionPacket(this.containerId, -1, ModuleActionPacket.SELECT_TAB, index, "", new byte[0]));
	}

	// ---- vanilla menu -----------------------------------------------------------------------------------------

	@Override
	public boolean stillValid(Player player) {
		return this.host.stillValid(player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!player.level().isClientSide())
			this.host.onGuiClosed(player, this.side);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		final Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem() || !(slot instanceof ModuleSlot ms))
			return ItemStack.EMPTY;
		if (ms.playerSlot && ms.getContainerSlot() == this.lockedSlot)
			return ItemStack.EMPTY;
		final GuiModule active = this.getActiveModule();
		final ItemStack stack = slot.getItem();
		final ItemStack copy = stack.copy();

		if (ms.playerSlot) {
			if (active == null || !active.allowShiftClick || active.slots.isEmpty())
				return ItemStack.EMPTY;
			final int start = this.slots.indexOf(active.slots.get(0));
			if (!this.moveItemStackTo(stack, start, start + active.slots.size(), false))
				return ItemStack.EMPTY;
		} else {
			if (!this.isPlayerInventoryShown())
				return ItemStack.EMPTY;
			// hotbar first, then main inventory
			if (!this.moveItemStackTo(stack, 27, 36, false) && !this.moveItemStackTo(stack, 0, 27, false))
				return ItemStack.EMPTY;
		}

		if (stack.isEmpty())
			slot.setByPlayer(ItemStack.EMPTY);
		else
			slot.setChanged();
		if (stack.getCount() == copy.getCount())
			return ItemStack.EMPTY;
		slot.onTake(player, stack);
		return copy;
	}

	// ---- syncing ----------------------------------------------------------------------------------------------

	@Override
	public void broadcastChanges() {
		super.broadcastChanges();
		if (this.player instanceof ServerPlayer sp) {
			final List<ModuleSyncPacket.Entry> changed = new ArrayList<>();
			for (final GuiModule m : this.modules)
				for (final Synced<?> s : m.synced)
					if (s.changedSinceLastSend()) {
						changed.add(new ModuleSyncPacket.Entry(m.index, s.key, encode(sp, s)));
						s.markSent();
					}
			if (!changed.isEmpty())
				NetworkHandler.sendToPlayer(new ModuleSyncPacket(this.containerId, changed), sp);
			for (final GuiModule m : this.modules)
				m.serverTick(sp);
		}
	}

	@SuppressWarnings("unchecked")
	private static <T> byte[] encode(ServerPlayer sp, Synced<T> s) {
		final RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), sp.registryAccess());
		((StreamCodec<RegistryFriendlyByteBuf, T>) s.codec).encode(buf, s.get());
		final byte[] out = new byte[buf.readableBytes()];
		buf.readBytes(out);
		return out;
	}

	@SuppressWarnings("unchecked")
	private <T> T decode(Synced<T> s, byte[] data) {
		final RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), this.player.registryAccess());
		return ((StreamCodec<RegistryFriendlyByteBuf, T>) s.codec).decode(buf);
	}

	/** Client: values arrived from the server. */
	public void handleSync(List<ModuleSyncPacket.Entry> entries) {
		for (final ModuleSyncPacket.Entry e : entries) {
			if (e.module() < 0 || e.module() >= this.modules.size())
				continue;
			final GuiModule m = this.modules.get(e.module());
			if (e.key() < 0 || e.key() >= m.synced.size())
				continue;
			this.applyClient(m.synced.get(e.key()), e.data());
		}
	}

	private <T> void applyClient(Synced<T> s, byte[] data) {
		s.clientValue = this.decode(s, data);
	}

	<T> void sendSyncedToServer(Synced<T> s, T value) {
		final RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), this.player.registryAccess());
		@SuppressWarnings("unchecked")
		final StreamCodec<RegistryFriendlyByteBuf, T> codec = (StreamCodec<RegistryFriendlyByteBuf, T>) s.codec;
		codec.encode(buf, value);
		final byte[] out = new byte[buf.readableBytes()];
		buf.readBytes(out);
		NetworkHandler.sendToServer(new ModuleActionPacket(this.containerId, s.owner.index, ModuleActionPacket.SET_VALUE, s.key, "", out));
	}

	void sendActionToServer(GuiModule m, int action, int value, String text) {
		NetworkHandler.sendToServer(new ModuleActionPacket(this.containerId, m.index, action, value, text, new byte[0]));
	}

	/** Server: a {@link ModuleActionPacket} arrived. */
	public void handleAction(ServerPlayer sender, ModuleActionPacket p) {
		if (p.module() == -1) {
			if (p.action() == ModuleActionPacket.SELECT_TAB && p.value() >= 0 && p.value() < this.modules.size())
				this.activeModule = p.value();
			return;
		}
		if (p.module() < 0 || p.module() >= this.modules.size())
			return;
		final GuiModule m = this.modules.get(p.module());
		if (p.action() == ModuleActionPacket.SET_VALUE) {
			if (p.value() >= 0 && p.value() < m.synced.size())
				this.applyServer(m.synced.get(p.value()), p.data());
		} else if (p.action() == ModuleActionPacket.REMOVE_MODULE) {
			if (m.isRemovable()) {
				this.host.removeModule(m, this.side, sender);
				sender.closeContainer();
				if (this.host instanceof BlockEntity be && !be.isRemoved())
					open(sender, be, this.side);
			}
		} else
			m.onAction(p.action(), p.value(), p.text(), sender);
	}

	private <T> void applyServer(Synced<T> s, byte[] data) {
		s.applyFromClient(this.decode(s, data));
	}

	/** Client: ask the server to uninstall a removable module. */
	public void requestRemove(GuiModule m) {
		NetworkHandler.sendToServer(new ModuleActionPacket(this.containerId, m.index, ModuleActionPacket.REMOVE_MODULE, 0, "", new byte[0]));
	}

	private enum EmptyHost implements ModuleHost {
		INSTANCE;

		@Override
		public void addModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		}

		@Override
		public boolean stillValid(Player player) {
			return false;
		}

		@Override
		public Component getGuiTitle() {
			return Component.empty();
		}
	}
}
