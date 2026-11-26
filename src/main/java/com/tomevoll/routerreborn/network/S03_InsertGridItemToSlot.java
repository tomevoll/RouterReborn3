package com.tomevoll.routerreborn.network;

import java.util.function.Supplier;

import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.network.NetworkEvent;

public class S03_InsertGridItemToSlot {
    GridItem grid;
    ItemStack item;
    int slotNumber;

    public S03_InsertGridItemToSlot(ItemStack item, GridItem grid, int slotNumber) {
        this.item = item;
        this.grid = grid;
        this.index = slotNumber;
    }

    public S03_InsertGridItemToSlot(FriendlyByteBuf buffer) {
        this.item = buffer.readItem();
        CompoundTag nbt = buffer.readNbt();
        this.grid = GridItem.fromNBT(nbt);
        this.index = buffer.readInt();
    }


    public static void encode(S03_InsertGridItemToSlot msg, FriendlyByteBuf buf) {
        buf.writeItem(msg.item);

        CompoundTag nbt = new CompoundTag();
        nbt = msg.grid.save(nbt);
        buf.writeNbt(nbt);
        buf.writeInt(msg.index);
    }

    public static class Handler {
        public static void handle(S03_InsertGridItemToSlot msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                // Work that needs to be threadsafe (most work)
                final ServerPlayer sender		= ctx.get().getSender();	// the client that sent this packet
                final AbstractContainerMenu container	= sender.containerMenu;
                if (container instanceof ContainerGridBase)
                    ((ContainerGridBase) container).insertGridToSlotHandler(sender,msg.grid, msg.item, msg.index);//  .onNetworkMessage(msg.id, msg.value, msg.senderModule, msg.value2);
            });
            ctx.get().setPacketHandled(true);
        }
    }

}
