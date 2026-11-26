package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.ModBlocks;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.ItemStack;

public class ItemColorHandler implements ItemColor {

	public static final ItemColorHandler	INSTANCE	= new ItemColorHandler();
	public static Random					rand		= new Random();

	public static void registerItemColors() {
		// DEBUG
		System.out.println("Registering item color handler");

		Minecraft.getInstance().getItemColors().register(INSTANCE, ModBlocks.COPPER_INGOT);
	}

	@Override
	public int getColor(ItemStack stack, int index) {

		if (stack.getItem().equals(ModBlocks.COPPER_INGOT.getItem()))
			return 0xFFd87d5b;

		return 0xFFFFFFFF;
	}
}
