package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.iface.IWrench;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Wrench. Sneak-using an item on a block skips the block's use method, so (like in 1.16) the wrench raytraces itself
 * on right click and forwards to the block; that is how sneak + wrench reaches the conduits and barrels.
 */
public class ItemWrench extends Item implements IWrench {

	public ItemWrench(Properties properties) {
		super(properties.stacksTo(1));
	}

	@Override
	public boolean doesSneakBypassUse(ItemStack stack, LevelReader world, BlockPos pos, Player player) {
		return false;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide())
			return InteractionResult.SUCCESS;

		final BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (hit.getType() != HitResult.Type.BLOCK)
			return InteractionResult.PASS;

		final BlockState state = level.getBlockState(hit.getBlockPos());
		InteractionResult res = state.useItemOn(player.getItemInHand(hand), level, player, hand, hit);
		if (res instanceof InteractionResult.TryEmptyHandInteraction)
			res = state.useWithoutItem(level, player, hit);
		return res.consumesAction() ? InteractionResult.SUCCESS : InteractionResult.PASS;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		return InteractionResult.PASS;
	}
}
