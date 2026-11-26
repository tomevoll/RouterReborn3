package com.tomevoll.routerreborn.gui.block.slots;

import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class GuiFurnaceResultSlot extends GuiSlot {
	private final Player	player;
	private int					removeCount;

	public GuiFurnaceResultSlot(Player player, Container inventoryIn, int slotIndex, int xPosition, int yPosition) {
		super(inventoryIn, slotIndex, xPosition, yPosition);
		this.player = player;
	}

	/**
	 * Decrease the size of the stack in slot (first int arg) by the amount of the second int arg. Returns the new stack.
	 */
	@Override
	public ItemStack decrStackSize(int amount) {
		if (this.hasItem())
			this.removeCount += Math.min(amount, this.getItem().getCount());

		return super.decrStackSize(amount);
	}

	/**
	 * Check if the stack is allowed to be placed in this slot, used for armor slots as well as furnace fuel.
	 */
	@Override
	public boolean mayPlace(ItemStack stack) {
		return false;
	}

	/**
	 * the itemStack passed in is the output - ie, iron ingots, and pickaxes, not ore and wood.
	 */
	@Override
	protected void onCrafting(ItemStack stack) {
		stack.onCrafting(this.player.level, this.player, this.removeCount);

		if (!this.player.level.isClientSide && this.inventory instanceof AbstractTileMachine)
			((AbstractTileMachine) this.inventory).giveXP(this.player, this.removeCount);

		this.removeCount = 0;
		net.minecraftforge.fml.hooks.BasicEventHooks.firePlayerSmeltedEvent(this.player, stack);
	}

	/**
	 * the itemStack passed in is the output - ie, iron ingots, and pickaxes, not ore and wood. Typically increases an internal count then calls onCrafting(item).
	 */
	@Override
	protected void onCrafting(ItemStack stack, int amount) {
		this.removeCount += amount;
		this.onCrafting(stack);

	}

	@Override
	public ItemStack onTake(Player thePlayer, ItemStack stack) {
		this.removeCount = stack.getCount();
		this.onCrafting(stack);
		super.onTake(thePlayer, stack);
		return stack;
	}
}