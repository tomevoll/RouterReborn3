package com.tomevoll.routerreborn.network;

import com.tomevoll.routerreborn.gui.framework.ModularMenu;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/**
 * Client to server: a control in a modular GUI was used. {@code module == -1} addresses the menu itself.
 * Negative actions are reserved by the framework; modules use action ids >= 0.
 */
public record ModuleActionPacket(int containerId, int module, int action, int value, String text, byte[] data) {
	public static final int	SELECT_TAB		= -1;
	public static final int	SET_VALUE		= -2;
	public static final int	REMOVE_MODULE	= -3;

	public ModuleActionPacket(RegistryFriendlyByteBuf buf) {
		this(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readUtf(1024), buf.readByteArray(1 << 16));
	}

	public static void encode(ModuleActionPacket msg, RegistryFriendlyByteBuf buf) {
		buf.writeVarInt(msg.containerId);
		buf.writeVarInt(msg.module);
		buf.writeVarInt(msg.action);
		buf.writeVarInt(msg.value);
		buf.writeUtf(msg.text, 1024);
		buf.writeByteArray(msg.data);
	}

	public static void handle(ModuleActionPacket msg, CustomPayloadEvent.Context ctx) {
		final ServerPlayer sender = ctx.getSender();
		ctx.enqueueWork(() -> {
			if (sender != null && sender.containerMenu instanceof ModularMenu menu && menu.containerId == msg.containerId && menu.stillValid(sender))
				menu.handleAction(sender, msg);
		});
		ctx.setPacketHandled(true);
	}
}
