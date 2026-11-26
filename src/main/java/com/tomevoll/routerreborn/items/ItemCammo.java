package com.tomevoll.routerreborn.items;

import com.tomevoll.routerreborn.iface.ICammo;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.registries.ForgeRegistries;

public class ItemCammo extends Item {

	public ItemCammo(Properties properties) {
		super(properties);

	}

	@Override
	public boolean doesSneakBypassUse(ItemStack stack, LevelReader world, BlockPos pos, Player player) {
		return false;
	}

	private BlockState getCammostate(ItemStack stack) {
		String blockname = null;

		if (stack.getTag() != null && stack.getTag().contains("cammoblock"))
			blockname = stack.getTag().getString("cammoblock");

		if (blockname != null) {
			final Block bl = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(blockname));
			if (bl != null)
				return bl.defaultBlockState();
		}

		return null;
	}

	private int getColor(ItemStack stack) {
		if (stack.getTag() != null && stack.getTag().contains("colorvalue")) {

			final int id = stack.getTag().getInt("colorvalue");
			return id;
		} else
			return -1;

	}

	@Override
	public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag nbt) {
		return super.initCapabilities(stack, nbt);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
		final ItemStack itemstack = playerIn.getItemInHand(handIn);
		if (!worldIn.isClientSide) {

			final BlockHitResult raytraceresult = getPlayerPOVHitResult(worldIn, playerIn, ClipContext.FluidMode.ANY);
			if (raytraceresult.getType() == HitResult.Type.MISS)
				return InteractionResultHolder.pass(itemstack);

			if (raytraceresult.getType() == HitResult.Type.BLOCK) {
				final BlockState block = worldIn.getBlockState(new BlockPos(raytraceresult.getPos()));

				if (block.hasTileEntity()) {
					final BlockEntity tile = worldIn.getBlockEntity(new BlockPos(raytraceresult.getPos()));
					if (tile instanceof ICammo) {
						final ICammo cammo = (ICammo) tile;
						cammo.setCammo(this.getCammostate(itemstack), this.getColor(itemstack));
					} else
						return InteractionResultHolder.pass(itemstack);

				} else // load block into cammo item
				if (playerIn.isShiftKeyDown()) {
					this.setCammostate(itemstack, block, block.getMaterial().getColor().colorValue);
					playerIn.displayClientMessage(new TextComponent("Loaded Block."), false);
				} else
					return InteractionResultHolder.pass(itemstack);

			} else
				return InteractionResultHolder.pass(itemstack);
		}
		return InteractionResultHolder.success(itemstack);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {

		return this.use(context.getLevel(), context.getPlayer(), context.getHand()).getType();
		// return InteractionResult.PASS;
	}

	private void setCammostate(ItemStack itemstack, BlockState block, int colorvalue) {
		final CompoundTag	tag	= new CompoundTag();

		final String		res	= block.getBlock().getRegistryName().getNamespace() + ":" + block.getBlock().getRegistryName().getPath();

		tag.putString("cammoblock", res);
		tag.putInt("colorvalue", colorvalue);
		itemstack.setTag(tag);
	}

}
