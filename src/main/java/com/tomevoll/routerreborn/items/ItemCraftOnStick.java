package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.item.container.WorkBenchContainerItem;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.Level;

public class ItemCraftOnStick extends Item {
	public ItemCraftOnStick(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
		final ItemStack itemstack = playerIn.getItemInHand(handIn);
		if (worldIn.isClientSide)
			return InteractionResultHolder.success(itemstack);// ActionResultType.SUCCESS;
		else {
			playerIn.openMenu(new SimpleMenuProvider((id, inventory, player) -> {
				return new WorkBenchContainerItem(id, inventory, ContainerLevelAccess.create(worldIn, player.blockPosition()));
			}, new TranslatableComponent("container.crafting")));

			return InteractionResultHolder.consume(itemstack);
		}
	}

}
