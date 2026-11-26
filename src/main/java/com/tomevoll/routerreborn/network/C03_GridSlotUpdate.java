package com.tomevoll.routerreborn.network;

import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class C03_GridSlotUpdate {
    GridItem item;
    public C03_GridSlotUpdate(GridItem item) {
        this.item = item;
    }
    public C03_GridSlotUpdate(FriendlyByteBuf buf) {
        this.item =  GridItem.fromNBT(buf.readNbt());
    }
    public static void encode(C03_GridSlotUpdate msg, FriendlyByteBuf buf) {

        CompoundTag nbt = new CompoundTag();
        nbt = msg.item.save(nbt);
        buf.writeNbt(nbt);
    }




    public static class Handler {
        public static void handle(C03_GridSlotUpdate msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                // Work that needs to be threadsafe (most work)
                final Minecraft mc			= Minecraft.getInstance();
                final AbstractContainerMenu	container	= mc.player.containerMenu;
                if (container instanceof ContainerGridBase)
                    ((ContainerGridBase) container).handleSlotUpdatePacket(msg.item);
            });
            ctx.get().setPacketHandled(true);
        }
    }

}
