package com.tomevoll.routerreborn.gui.craftgrid.beta;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.RecipeHolder;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

public class CraftResultSlotEx extends ResultSlot {
    ContainerGridBase grid;
    private final Player player;
    public CraftResultSlotEx(Player player, CraftingContainer craftingInventory, Container inventoryIn, int slotIndex, int xPosition, int yPosition, ContainerGridBase grid) {
        super(player, craftingInventory, inventoryIn, slotIndex, xPosition, yPosition);
        this.grid = grid;
        this.player = player;
    }

    @Override
    protected void onCrafting(ItemStack stack) {
        Recipe<?> recipe = ((RecipeHolder)this.inventory).getRecipeUsed();
        super.onCrafting(stack);
       if(recipe != null)  grid.onCraftin(recipe, this.player);
    }
    public ItemStack decrStackSize(int amount) {

       ItemStack res = super.decrStackSize(amount);

       if(res.isEmpty()) res.setCount(0);
        this.getItem().setCount(0);

        return res;
    }

}
