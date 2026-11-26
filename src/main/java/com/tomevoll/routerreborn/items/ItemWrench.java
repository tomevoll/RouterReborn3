package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.iface.IWrench;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;

public class ItemWrench extends Item implements IWrench {

	public ItemWrench(Properties properties) {
		super(properties.stacksTo(1));

	}

	@Override
	public boolean doesSneakBypassUse(ItemStack stack, LevelReader world, BlockPos pos, Player player) {
		return false;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
		final ItemStack itemstack = playerIn.getItemInHand(handIn);
		if (!worldIn.isClientSide) {

			final BlockHitResult raytraceresult = getPlayerPOVHitResult(worldIn, playerIn, ClipContext.FluidMode.ANY);
			if (raytraceresult.getType() == HitResult.Type.MISS)
				return InteractionResultHolder.pass(itemstack);

			if (raytraceresult.getType() == HitResult.Type.BLOCK) {
				final BlockState block = worldIn.getBlockState(new BlockPos(raytraceresult.getHitVec()));
				if (block.use(worldIn, playerIn, handIn, raytraceresult) == InteractionResult.SUCCESS)
					return InteractionResultHolder.success(itemstack);
				else
					return InteractionResultHolder.pass(itemstack);

			}
		}
		return InteractionResultHolder.success(itemstack);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		return InteractionResult.PASS;
	}

}
