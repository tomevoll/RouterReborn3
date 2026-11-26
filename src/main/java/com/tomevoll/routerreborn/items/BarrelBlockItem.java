package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.BlockBarrel;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemHandlerHelper;

public class BarrelBlockItem extends BlockItem {

	public BarrelBlockItem(Block blockIn, Properties builder) {
		super(blockIn, builder);
	}

	@Override
	public boolean doesSneakBypassUse(ItemStack stack, LevelReader world, BlockPos pos, Player player) {
		return false;
	}

	/** Sneak + right click a lower tier barrel with a single barrel item: upgrade it in place, keeping the contents. */
	@Override
	public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
		final Player player = context.getPlayer();
		if (player == null || !player.isShiftKeyDown() || stack.getCount() != 1)
			return super.onItemUseFirst(stack, context);

		final Level level = context.getLevel();
		final BlockPos pos = context.getClickedPos();
		final BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof BlockBarrel barrel))
			return super.onItemUseFirst(stack, context);

		final int oldTier = level.getBlockEntity(pos) instanceof TileEntityBarrel t ? t.tier : 1;
		final InteractionResult res = barrel.activate(state, level, pos, player, context.getHand());
		if (res != InteractionResult.CONSUME)
			return super.onItemUseFirst(stack, context);

		if (!level.isClientSide()) {
			final ItemStack oldBarrel = new ItemStack(oldTier == 1 ? ModBlocks.BLOCK_BARREL_T1.get() : ModBlocks.BLOCK_BARREL_T2.get());
			stack.shrink(1);
			// the old barrel goes back into the hand slot the upgrade came from
			if (player.getItemInHand(context.getHand()).isEmpty())
				player.setItemInHand(context.getHand(), oldBarrel);
			else
				ItemHandlerHelper.giveItemToPlayer(player, oldBarrel);
		}
		return res;
	}
}
