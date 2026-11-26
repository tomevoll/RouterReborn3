package com.tomevoll.routerreborn.gui.craftgrid.beta;

import com.tomevoll.routerreborn.gui.craftgrid.beta.inventory.InventoryGridItem;
import com.tomevoll.routerreborn.network.C02_CompleteGridList;
import com.tomevoll.routerreborn.network.NetworkHandler;
import com.tomevoll.routerreborn.network.S02_PlayerPickupGridPacket;
import com.tomevoll.routerreborn.network.S03_InsertGridItemToSlot;
import com.tomevoll.routerreborn.tileentity.TileEntityController;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.inventory.container.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

public class GridSlot {

    public int                x     = 0;
    public int                y     = 0;
    private int               index = -1;
    private InventoryGridItem inventory;


    public GridSlot(int x, int y, InventoryGridItem inv, int index) {
        this.x = x;
        this.y = y;
        this.inventory = inv;
        this.data3d = index;
    }

    public ItemStack getItem() {
        if (index < 0 || index >= inventory.getContainerSize())
            return ItemStack.EMPTY;

        return inventory.getItem(index).getItem();
    }

    public boolean isInWorldBounds()
    {
        return inventory.getGridItem(index) != null;
    }

    public GridItem getGridItem() {
        if (index < 0)
            return null;

        return inventory.getGridItem(index);
    }

}
