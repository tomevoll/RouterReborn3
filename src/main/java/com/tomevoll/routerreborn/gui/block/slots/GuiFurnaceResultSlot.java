package com.tomevoll.routerreborn.gui.block.slots;

import com.tomevoll.routerreborn.gui.framework.ModuleSlot;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Machine output slot: take-only, fires the smelted event and gives the machine's stored XP (like vanilla's furnace slot). */
public class GuiFurnaceResultSlot extends ModuleSlot {
	private final Player	player;
	private int				removeCount;

	public GuiFurnaceResultSlot(Player player, Container container, int index, int x, int y) {
		super(container, index, x, y);
		this.player = player;
		this.outputOnly();
	}

	@Override
	public ItemStack remove(int amount) {
		if (this.hasItem())
			this.removeCount += Math.min(amount, this.getItem().getCount());
		return super.remove(amount);
	}

	@Override
	public void onTake(Player player, ItemStack carried) {
		this.checkTakeAchievements(carried);
		super.onTake(player, carried);
	}

	@Override
	protected void onQuickCraft(ItemStack picked, int count) {
		this.removeCount += count;
		this.checkTakeAchievements(picked);
	}

	@Override
	protected void checkTakeAchievements(ItemStack carried) {
		carried.onCraftedBy(this.player, this.removeCount);
		if (!this.player.level().isClientSide() && this.container instanceof AbstractTileMachine machine)
			machine.giveXP(this.player, this.removeCount);
		this.removeCount = 0;
		net.minecraftforge.event.ForgeEventFactory.firePlayerSmeltedEvent(this.player, carried);
	}
}
