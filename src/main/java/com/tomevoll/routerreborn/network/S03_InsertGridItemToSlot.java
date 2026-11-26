package com.tomevoll.routerreborn.network;

import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Client to server: shift-click on a storage entry moved items from it into a player inventory slot. */
public class S03_InsertGridItemToSlot {
	GridItem	grid;
	ItemStack	item;
	int			slotNumber;

	public S03_InsertGridItemToSlot(ItemStack item, GridItem grid, int slotNumber) {
		this.item = item;
		this.grid = grid;
		this.slotNumber = slotNumber;
	}

	public S03_InsertGridItemToSlot(RegistryFriendlyByteBuf buf) {
		this.item = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
		this.grid = GridItem.read(buf);
		this.slotNumber = buf.readVarInt();
	}

	public static void encode(S03_InsertGridItemToSlot msg, RegistryFriendlyByteBuf buf) {
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, msg.item);
		msg.grid.write(buf);
		buf.writeVarInt(msg.slotNumber);
	}

	public static void handle(S03_InsertGridItemToSlot msg, CustomPayloadEvent.Context ctx) {
		ctx.enqueueWork(() -> {
			final ServerPlayer sender = ctx.getSender();
			if (sender != null && sender.containerMenu instanceof ContainerGridBase container)
				container.insertGridToSlotHandler(sender, msg.grid, msg.item, msg.slotNumber);
		});
		ctx.setPacketHandled(true);
	}
}
