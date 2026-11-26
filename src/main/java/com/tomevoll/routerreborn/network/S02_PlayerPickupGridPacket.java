package com.tomevoll.routerreborn.network;

import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Client to server: the player picked items up from (isPickup) or put the carried stack into a storage entry. */
public class S02_PlayerPickupGridPacket {
	ItemStack		item;
	GridItem		grid;
	ContainerInput	type;
	boolean			isPickup;
	int				dragType;

	public S02_PlayerPickupGridPacket(ItemStack stack, GridItem grid, ContainerInput type, boolean isPickup, int dragType) {
		this.item = stack;
		this.grid = grid;
		this.type = type;
		this.isPickup = isPickup;
		this.dragType = dragType;
	}

	public S02_PlayerPickupGridPacket(RegistryFriendlyByteBuf buf) {
		this.type = ContainerInput.STREAM_CODEC.decode(buf);
		this.item = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
		this.grid = GridItem.read(buf);
		this.isPickup = buf.readBoolean();
		this.dragType = buf.readVarInt();
	}

	public static void encode(S02_PlayerPickupGridPacket msg, RegistryFriendlyByteBuf buf) {
		ContainerInput.STREAM_CODEC.encode(buf, msg.type);
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, msg.item);
		msg.grid.write(buf);
		buf.writeBoolean(msg.isPickup);
		buf.writeVarInt(msg.dragType);
	}

	public static void handle(S02_PlayerPickupGridPacket msg, CustomPayloadEvent.Context ctx) {
		ctx.enqueueWork(() -> {
			final ServerPlayer sender = ctx.getSender();
			if (sender != null && sender.containerMenu instanceof ContainerGridBase container)
				container.playerPickupGridHandler(sender, msg.grid, msg.item, msg.type, msg.isPickup, msg.dragType);
		});
		ctx.setPacketHandled(true);
	}
}
