package com.tomevoll.routerreborn.gui.block.slots;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class GuiSlot extends Slot {

	private boolean visible = true;

	public GuiSlot(Container inventoryIn, int index, int xPosition, int yPosition) {
		super(inventoryIn, index, xPosition, yPosition);
	}

	@Override
	public boolean mayPickup(Player playerIn) {
		return this.visible;
	}

	public GuiSlot hide() {
		this.visible = false;
		return this;
	}

	/**
	 * Actualy only call when we want to render the white square effect over the slots. Return always True, except for the armor slot of the Donkey/Mule (we can't interact with the Undead and Skeleton horses)
	 */
	@Override
	@OnlyIn(Dist.CLIENT)
	public boolean isActive() {
		return this.visible;
	}

	/**
	 * Check if the stack is allowed to be placed in this slot, used for armor slots as well as furnace fuel.
	 */
	@Override
	public boolean mayPlace(ItemStack stack) {
		return this.visible;
	}

	public boolean isVisible() {
		return this.visible;
	}

	public GuiSlot showTitle() {
		this.visible = true;
		return this;
	}

}
