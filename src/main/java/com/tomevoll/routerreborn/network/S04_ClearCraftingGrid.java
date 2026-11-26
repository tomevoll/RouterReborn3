package com.tomevoll.routerreborn.network;

import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Client to server: move everything in the terminal's crafting grid back into storage. */
public class S04_ClearCraftingGrid {

	int slotNumber;

	public S04_ClearCraftingGrid() {
		this.slotNumber = 1;
	}

	public S04_ClearCraftingGrid(RegistryFriendlyByteBuf buf) {
		this.slotNumber = buf.readVarInt();
	}

	public static void encode(S04_ClearCraftingGrid msg, RegistryFriendlyByteBuf buf) {
		buf.writeVarInt(msg.slotNumber);
	}

	public static void handle(S04_ClearCraftingGrid msg, CustomPayloadEvent.Context ctx) {
		ctx.enqueueWork(() -> {
			final ServerPlayer sender = ctx.getSender();
			if (sender != null && sender.containerMenu instanceof ContainerGridBase container)
				container.clearCraftingGrid(sender);
		});
		ctx.setPacketHandled(true);
	}
}
