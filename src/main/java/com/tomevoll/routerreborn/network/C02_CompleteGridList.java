package com.tomevoll.routerreborn.network;

import java.util.ArrayList;
import java.util.List;

import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Server to client: the complete list of storage entries for the open storage terminal. */
public class C02_CompleteGridList {
	List<GridItem> gridItems;

	public C02_CompleteGridList(List<GridItem> gridItems) {
		this.gridItems = gridItems;
	}

	public C02_CompleteGridList(RegistryFriendlyByteBuf buf) {
		final int n = buf.readVarInt();
		this.gridItems = new ArrayList<>(n);
		for (int i = 0; i < n; i++)
			this.gridItems.add(GridItem.read(buf));
	}

	public static void encode(C02_CompleteGridList msg, RegistryFriendlyByteBuf buf) {
		buf.writeVarInt(msg.gridItems.size());
		for (final GridItem grid : msg.gridItems)
			grid.write(buf);
	}

	public static void handle(C02_CompleteGridList msg, CustomPayloadEvent.Context ctx) {
		ctx.enqueueWork(() -> ClientHandler.handle(msg));
		ctx.setPacketHandled(true);
	}

	private static final class ClientHandler {
		static void handle(C02_CompleteGridList msg) {
			final var player = Minecraft.getInstance().player;
			if (player != null && player.containerMenu instanceof ContainerGridBase container)
				container.handleSetAllGridItemsPacket(msg.gridItems);
		}
	}
}
