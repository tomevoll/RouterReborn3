package com.tomevoll.routerreborn.network;

import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class S04_ClearCraftingGrid {

    int slotNumber;

    public S04_ClearCraftingGrid() {

        this.index = 1;
    }

    public S04_ClearCraftingGrid(FriendlyByteBuf buffer) {

        this.index = buffer.readInt();
    }


    public static void encode(S04_ClearCraftingGrid msg, FriendlyByteBuf buf) {


        buf.writeInt(1);
    }

    public static class Handler {
        public static void handle(S04_ClearCraftingGrid msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                // Work that needs to be threadsafe (most work)
                final ServerPlayer sender		= ctx.get().getSender();	// the client that sent this packet
                final AbstractContainerMenu container	= sender.containerMenu;
                if (container instanceof ContainerGridBase)
                    ((ContainerGridBase) container).clearCraftingGrid(sender);
            });
            ctx.get().setPacketHandled(true);
        }
    }

}
