package com.tomevoll.routerreborn.network;

import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.ContainerGridBase;
import com.tomevoll.routerreborn.gui.craftgrid.beta.GridItem;
import com.tomevoll.routerreborn.gui.item.container.ItemContainerBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class C02_CompleteGridList {
    List<GridItem> gridItems;
    public C02_CompleteGridList(List<GridItem> gridItems) {
        this.gridItems = gridItems;
    }
    public C02_CompleteGridList(FriendlyByteBuf buf) {
        ListTag lst = buf.readNbt().getList("list", Constants.NBT.TAG_COMPOUND);
        gridItems = new ArrayList<>();

        for(int x = 0; x < lst.size(); x++)
        {
            CompoundTag nbt = lst.getCompound(x);
            GridItem item = GridItem.fromNBT(nbt);
            gridItems.add(item);
        }

    }
    public static void encode(C02_CompleteGridList msg, FriendlyByteBuf buf) {

        ListTag lst = new ListTag();
        for(GridItem grid : msg.gridItems)
        {
            CompoundTag nbt = new CompoundTag();
            grid.save(nbt);
            lst.add(nbt);
        }
        CompoundTag nbt = new CompoundTag();
        nbt.put("list",lst);
        buf.writeNbt(nbt);
    }
    public static class Handler {
        public static void handle(C02_CompleteGridList msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                // Work that needs to be threadsafe (most work)
                final Minecraft mc			= Minecraft.getInstance();
                final AbstractContainerMenu container	= mc.player.containerMenu;
                if (container instanceof ContainerGridBase)
                    ((ContainerGridBase) container).handleSetAllGridItemsPacket(msg.gridItems);
            });
            ctx.get().setPacketHandled(true);
        }
    }

}
