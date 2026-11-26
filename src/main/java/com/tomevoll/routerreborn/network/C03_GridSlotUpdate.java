package com.tomevoll.routerreborn.network;

import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Server to client: one changed storage entry of the open storage terminal. */
public class C03_GridSlotUpdate {
	GridItem item;

	public C03_GridSlotUpdate(GridItem item) {
		this.item = item;
	}

	public C03_GridSlotUpdate(RegistryFriendlyByteBuf buf) {
		this.item = GridItem.read(buf);
	}

	public static void encode(C03_GridSlotUpdate msg, RegistryFriendlyByteBuf buf) {
		msg.item.write(buf);
	}

	public static void handle(C03_GridSlotUpdate msg, CustomPayloadEvent.Context ctx) {
		ctx.enqueueWork(() -> ClientHandler.handle(msg));
		ctx.setPacketHandled(true);
	}

	private static final class ClientHandler {
		static void handle(C03_GridSlotUpdate msg) {
			final var player = Minecraft.getInstance().player;
			if (player != null && player.containerMenu instanceof ContainerGridBase container)
				container.handleSlotUpdatePacket(msg.item);
		}
	}
}
