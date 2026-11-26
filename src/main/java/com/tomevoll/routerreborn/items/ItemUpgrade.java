package com.tomevoll.routerreborn.items;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.blocks.BlockConduit;
import com.tomevoll.routerreborn.items.IUpgradable.UPGRADEINSTALLSTATE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Upgrade item: sneak-use on an {@link IUpgradable} block (on a conduit: on the connector plate) installs it. */
public class ItemUpgrade extends Item {

	final String upgName;

	public ItemUpgrade(String upgname, Properties properties) {
		super(properties);
		this.upgName = upgname;
	}

	@Override
	public boolean doesSneakBypassUse(ItemStack stack, LevelReader world, BlockPos pos, Player player) {
		return world.getBlockEntity(pos) instanceof IUpgradable;
	}

	InteractionResult installUpgrade(@Nullable BlockEntity tile, Player player, @Nullable Direction side) {
		if (!(tile instanceof IUpgradable upgradable))
			return InteractionResult.FAIL;

		final UPGRADEINSTALLSTATE status = upgradable.onUpgradeUsed(this, side);
		switch (status) {
		case INSTALL_OK:
			player.sendSystemMessage(Component.literal(this.upgName + " installed."));
			return InteractionResult.SUCCESS;
		case INSTALL_ALREADY_INSTALLED:
			player.sendSystemMessage(Component.literal(this.upgName + " is already installed."));
			return InteractionResult.FAIL;
		case NOT_VALID:
			player.sendSystemMessage(Component.literal(this.upgName + " upgrade not valid for this machine."));
			return InteractionResult.FAIL;
		case NOT_EXTRACT_MODE:
			player.sendSystemMessage(Component.literal(this.upgName + " only valid on connectors set to Extract."));
			return InteractionResult.FAIL;
		default:
			player.sendSystemMessage(Component.literal("Upgrade install failed."));
			return InteractionResult.FAIL;
		}
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		return InteractionResult.PASS;
	}

	@Override
	public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
		final Level level = context.getLevel();
		final Player player = context.getPlayer();
		if (level.isClientSide() || player == null || !player.isShiftKeyDown())
			return super.onItemUseFirst(stack, context);

		final BlockPos pos = context.getClickedPos();
		final BlockEntity tile = level.getBlockEntity(pos);
		final BlockState state = level.getBlockState(pos);
		final InteractionResult res;
		if (state.getBlock() instanceof BlockConduit conduit) {
			// the click location is the same point the old code got by raytracing again
			final Direction connector = conduit.getConnectorDirectionHit(state, pos, context.getClickLocation());
			res = connector != null ? this.installUpgrade(tile, player, connector) : InteractionResult.FAIL;
		} else
			res = this.installUpgrade(tile, player, null);

		if (res == InteractionResult.SUCCESS)
			player.getItemInHand(context.getHand()).shrink(1);
		return res;
	}
}
