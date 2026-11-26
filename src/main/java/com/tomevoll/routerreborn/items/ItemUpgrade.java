package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.blocks.BlockConduit;
import com.tomevoll.routerreborn.items.IUpgradable.UPGRADEINSTALLSTATE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;

public class ItemUpgrade extends Item {

	String upgName = "";

	public ItemUpgrade(String upgname, Properties properties) {
		super(properties);
		this.upgName = upgname;
	}

	@Override
	public boolean doesSneakBypassUse(ItemStack stack, LevelReader world, BlockPos pos, Player player) {
		return world.getBlockEntity(pos) instanceof IUpgradable;
	}

	InteractionResult installUpgrade(Item item, BlockEntity tile, Player player, Direction side) {

		UPGRADEINSTALLSTATE status;

		if (tile instanceof IUpgradable) {
			status = ((IUpgradable) tile).onUpgradeUsed(this, side);

			switch (status) {
			case INSTALL_OK:
				player.displayClientMessage(new TextComponent(this.upgName + " installed."), false);
				return InteractionResult.SUCCESS;
			case INSTALL_ALREADY_INSTALLED:
				player.displayClientMessage(new TextComponent(this.upgName + " is already installed."), false);

				return InteractionResult.FAIL;
			case NOT_VALID:
				player.displayClientMessage(new TextComponent(this.upgName + " upgrade not valid for this machine."), false);

				return InteractionResult.FAIL;
			case NOT_EXTRACT_MODE:

				player.displayClientMessage(new TextComponent(this.upgName + " only valid on connectors set to Extract."), false);

				return InteractionResult.FAIL;
			default:
				player.displayClientMessage(new TextComponent("Upgrade install failed."), false);

				return InteractionResult.FAIL;
			}

		} else
			return InteractionResult.FAIL;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {

		return InteractionResult.PASS;
	}

	@Override
	public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {

		final Level world = context.getLevel();

		if (world.isClientSide)
			return super.onItemUseFirst(stack, context);
		InteractionResult res = null;

		if (context.getPlayer().isShiftKeyDown()) {
			final BlockEntity	tile	= context.getLevel().getBlockEntity(context.getPos());

			final Block			bl		= context.getLevel().getBlockState(context.getPos()).getBlock();
			if (bl instanceof BlockConduit) {
				final BlockHitResult	raytraceresult	= getPlayerPOVHitResult(context.getLevel(), context.getPlayer(), ClipContext.FluidMode.ANY);
				final Direction				connector		= ((BlockConduit) bl).getConnectorDirectionHit(context.getLevel().getBlockState(context.getPos()), world, context.getPos(), raytraceresult);
				if (connector != null)
					res = this.installUpgrade(this, tile, context.getPlayer(), connector);
				else
					res = InteractionResult.FAIL;
			} else
				res = this.installUpgrade(this, tile, context.getPlayer(), null);
			if (res == InteractionResult.SUCCESS)
				context.getPlayer().getItemInHand(context.getHand()).shrink(1);

			return res;

			// return super.onItemUseFirst(player, world, pos, side, hitX, hitY, hitZ, hand);
		} else
			return super.onItemUseFirst(stack, context);

	}

}
