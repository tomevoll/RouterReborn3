package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.BlockBarrel;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;

public class BarrelBlockItem extends BlockItem {

	public BarrelBlockItem(Block blockIn, Properties builder) {
		super(blockIn, builder);

	}

	@Override
	public boolean doesSneakBypassUse(ItemStack stack, LevelReader world, BlockPos pos, Player player) {
		return false;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
		return super.use(worldIn, playerIn, handIn);
	}

	@Override
	public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {

		// if (world.isClientSide)
		// return super.onItemUseFirst(stack, context);

		if (context.getPlayer().isShiftKeyDown() && stack.getCount() == 1) {
			final BlockState tile = context.getLevel().getBlockState(context.getPos());

			if (tile.getBlock() instanceof BlockBarrel) {

				final TileEntityBarrel	barrel		= (TileEntityBarrel) context.getLevel().getBlockEntity(context.getPos());
				final int				old_tier	= barrel != null ? barrel.tier : 1;
				final InteractionResult	res			= ((BlockBarrel) tile.getBlock()).use(tile, context.getLevel(), context.getPos(), context.getPlayer(), context.getHand(), null);
				if (res == InteractionResult.CONSUME) {
					stack.shrink(1);
					ItemHandlerHelper.giveItemToPlayer(context.getPlayer(), old_tier == 1 ? new ItemStack(ModBlocks.BLOCK_BARREL_T1) : new ItemStack(ModBlocks.BLOCK_BARREL_T2));

					return res;
				} else
					return super.onItemUseFirst(stack, context);
			}

			// return super.onItemUseFirst(player, world, pos, side, hitX, hitY, hitZ, hand);
		}

		return super.onItemUseFirst(stack, context);

	}

}
