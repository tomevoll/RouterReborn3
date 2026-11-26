package com.tomevoll.routerreborn.items;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.iface.ICammo;
import com.tomevoll.routerreborn.tileentity.TileConduit;
import com.tomevoll.routerreborn.util.ItemNbt;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Camouflage tool: sneak-use on a normal block stores it; use on a camouflageable block entity ({@link ICammo})
 * toggles the stored camouflage on it.
 */
public class ItemCammo extends Item {

	public ItemCammo(Properties properties) {
		super(properties);
	}

	@Override
	public boolean doesSneakBypassUse(ItemStack stack, LevelReader world, BlockPos pos, Player player) {
		return false;
	}

	private static @Nullable BlockState getCammostate(ItemStack stack) {
		final CompoundTag tag = ItemNbt.get(stack);
		return tag == null ? null : TileConduit.blockFromId(tag.getStringOr("cammoblock", ""));
	}

	private static int getColor(ItemStack stack) {
		final CompoundTag tag = ItemNbt.get(stack);
		return tag == null ? -1 : tag.getIntOr("colorvalue", -1);
	}

	private static void setCammostate(ItemStack stack, BlockState block, int colorvalue) {
		final CompoundTag tag = new CompoundTag();
		tag.putString("cammoblock", TileConduit.idOf(block));
		tag.putInt("colorvalue", colorvalue);
		ItemNbt.set(stack, tag);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		final ItemStack itemstack = player.getItemInHand(hand);
		if (level.isClientSide())
			return InteractionResult.SUCCESS;

		final BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (hit.getType() != HitResult.Type.BLOCK)
			return InteractionResult.PASS;

		final BlockPos pos = hit.getBlockPos();
		final BlockState block = level.getBlockState(pos);

		if (block.hasBlockEntity()) {
			final BlockEntity tile = level.getBlockEntity(pos);
			if (!(tile instanceof ICammo cammo))
				return InteractionResult.PASS;
			cammo.setCammo(getCammostate(itemstack), getColor(itemstack));
		} else if (player.isShiftKeyDown()) {
			// load block into cammo item
			setCammostate(itemstack, block, block.getMapColor(level, pos).col);
			player.sendSystemMessage(Component.literal("Loaded Block."));
		} else
			return InteractionResult.PASS;

		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		final Player player = context.getPlayer();
		if (player == null)
			return InteractionResult.PASS;
		return this.use(context.getLevel(), player, context.getHand());
	}
}
