package com.tomevoll.routerreborn.network;

import java.util.ArrayList;
import java.util.List;

import com.tomevoll.routerreborn.gui.framework.ModularMenu;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Server to client: changed {@link com.tomevoll.routerreborn.gui.framework.Synced} values of an open modular GUI. */
public record ModuleSyncPacket(int containerId, List<Entry> entries) {

	public record Entry(int module, int key, byte[] data) {
	}

	public ModuleSyncPacket(RegistryFriendlyByteBuf buf) {
		this(buf.readVarInt(), readEntries(buf));
	}

	private static List<Entry> readEntries(RegistryFriendlyByteBuf buf) {
		final int n = buf.readVarInt();
		final List<Entry> l = new ArrayList<>(n);
		for (int i = 0; i < n; i++)
			l.add(new Entry(buf.readVarInt(), buf.readVarInt(), buf.readByteArray()));
		return l;
	}

	public static void encode(ModuleSyncPacket msg, RegistryFriendlyByteBuf buf) {
		buf.writeVarInt(msg.containerId);
		buf.writeVarInt(msg.entries.size());
		for (final Entry e : msg.entries) {
			buf.writeVarInt(e.module);
			buf.writeVarInt(e.key);
			buf.writeByteArray(e.data);
		}
	}

	public static void handle(ModuleSyncPacket msg, CustomPayloadEvent.Context ctx) {
		ctx.enqueueWork(() -> ClientHandler.handle(msg));
		ctx.setPacketHandled(true);
	}

	private static final class ClientHandler {
		static void handle(ModuleSyncPacket msg) {
			final var player = Minecraft.getInstance().player;
			if (player != null && player.containerMenu instanceof ModularMenu menu && menu.containerId == msg.containerId)
				menu.handleSync(msg.entries);
		}
	}
}
