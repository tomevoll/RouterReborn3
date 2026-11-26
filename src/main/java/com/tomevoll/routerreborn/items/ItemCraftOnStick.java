package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.gui.item.container.WorkBenchContainerItem;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Portable crafting table. */
public class ItemCraftOnStick extends Item {
	public ItemCraftOnStick(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide())
			return InteractionResult.SUCCESS;

		player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new WorkBenchContainerItem(id, inventory, ContainerLevelAccess.create(level, p.blockPosition())),
				Component.translatable("container.crafting")));
		return InteractionResult.CONSUME;
	}
}
