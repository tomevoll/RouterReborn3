package com.tomevoll.routerreborn.network;

import java.util.function.Supplier;

import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.network.NetworkEvent;

public class S02_PlayerPickupGridPacket {
    ItemStack item;
    GridItem grid;
    ClickType type;
    boolean isPickup;
    int dragType;

    public S02_PlayerPickupGridPacket(ItemStack stack, GridItem grid, ClickType type, boolean isPickup, int dragType) {
        this.item = stack;
        this.grid = grid;
        this.type = type;
        this.isPickup = isPickup;
        this.dragType = dragType;
    }

    public S02_PlayerPickupGridPacket(FriendlyByteBuf buffer) {
        this.type = buffer.readEnum(ClickType.class);
        this.item = buffer.readItem();
        CompoundTag nbt = buffer.readNbt();
        this.grid = GridItem.fromNBT(nbt);
        this.isPickup = buffer.readBoolean();
        this.dragType = buffer.readInt();
    }


    public static class Handler {
        public static void handle(S02_PlayerPickupGridPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                // Work that needs to be threadsafe (most work)
                final ServerPlayer sender		= ctx.get().getSender();	// the client that sent this packet
                final AbstractContainerMenu container	= sender.containerMenu;
                if (container instanceof ContainerGridBase)
                    ((ContainerGridBase) container).playerPickupGridHandler(sender,msg.grid, msg.item, msg.type, msg.isPickup,msg.dragType);//  .onNetworkMessage(msg.id, msg.value, msg.senderModule, msg.value2);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static void encode(S02_PlayerPickupGridPacket msg, FriendlyByteBuf buf) {
        buf.writeEnum(msg.type);
        buf.writeItem(msg.item);

        CompoundTag nbt = new CompoundTag();
        nbt = msg.grid.save(nbt);
        buf.writeNbt(nbt);
        buf.writeBoolean(msg.isPickup);
        buf.writeInt(msg.dragType);
    }


}
