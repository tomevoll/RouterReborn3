package com.tomevoll.routerreborn.items.tool;

import java.util.List;

import com.tomevoll.routerreborn.RouterReborn;
import com.tomevoll.routerreborn.util.ItemNbt;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Pickaxe + shovel that mines 1x1, 3x3 or 5x5 (sneak + use cycles the mode, sneaking while mining forces 1x1),
 * places torches from the inventory on use, and gives a movement speed boost while held.
 * <p>
 * Mode and sneak state are stored in the stack's custom data ("mode", "sneaking"); the client highlight renderer reads
 * "mode" from there.
 */
public class SuperPickaxe extends Item {

	/** Harvest level 4 (netherite), 2500 uses, speed 8, enchantability 22. Repair item is redstone (set below). */
	public static final ToolMaterial	MATERIAL				= new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2500, 8.0F, 0.0F, 22, ItemTags.DIAMOND_TOOL_MATERIALS);
	private static final Identifier		SPRINTING_SPEED_BOOST	= Identifier.fromNamespaceAndPath(RouterReborn.MODID, "pickaxe_speed_boost");

	/** Set while the extra blocks are broken through the game mode, which calls {@link #onBlockStartBreak} again. */
	private static final ThreadLocal<Boolean> BREAKING_AREA = ThreadLocal.withInitial(() -> false);

	private static Item.Properties toolProperties(Item.Properties properties) {
		final HolderGetter<Block> blocks = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
		return properties.pickaxe(MATERIAL, 1.0F, -2.8F)
				// mines like a pickaxe and a shovel
				.component(DataComponents.TOOL, new Tool(List.of(
						Tool.Rule.deniesDrops(blocks.getOrThrow(MATERIAL.incorrectBlocksForDrops())),
						Tool.Rule.minesAndDrops(blocks.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), MATERIAL.speed()),
						Tool.Rule.minesAndDrops(blocks.getOrThrow(BlockTags.MINEABLE_WITH_SHOVEL), MATERIAL.speed())), 1.0F, 1, true))
				.repairable(Items.REDSTONE)
				.attributes(ItemAttributeModifiers.builder()
						.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
						.add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.8, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
						.add(Attributes.MOVEMENT_SPEED, new AttributeModifier(SPRINTING_SPEED_BOOST, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.MAINHAND)
						.build());
	}

	public SuperPickaxe(Item.Properties properties) {
		super(toolProperties(properties));
	}

	// ---- stack state -----------------------------------------------------------------------------------------

	private static int getMode(ItemStack stack) {
		return ItemNbt.getOrEmpty(stack).getIntOr("mode", 0);
	}

	private static boolean isSneaking(ItemStack stack) {
		return ItemNbt.getOrEmpty(stack).getBooleanOr("sneaking", false);
	}

	private static void setSneaking(ItemStack stack, boolean sneaking) {
		if (isSneaking(stack) != sneaking)
			ItemNbt.update(stack, t -> t.putBoolean("sneaking", sneaking));
	}

	private static boolean isAlmostBroken(ItemStack stack) {
		return stack.getDamageValue() >= stack.getMaxDamage() - 1;
	}

	// ---- behaviour -------------------------------------------------------------------------------------------

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		if (isAlmostBroken(stack))
			return true;
		setSneaking(stack, entity.isShiftKeyDown());
		return false;
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		final int	mode	= getMode(stack);
		final float	blocks	= mode == 0 || isSneaking(stack) ? 1 : mode == 1 ? 3 : 6;
		return super.getDestroySpeed(stack, state) / blocks;
	}

	/** Use (not sneaking) places a torch from the inventory. */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		final Player player = context.getPlayer();
		if (player != null && !player.isShiftKeyDown()) {
			final int slot = player.getInventory().findSlotMatchingItem(new ItemStack(Items.TORCH));
			if (slot > -1) {
				final ItemStack			torch		= player.getInventory().getItem(slot);
				final BlockPlaceContext	icontext	= new BlockPlaceContext(player, context.getHand(), torch, getPlayerPOVHitResult(context.getLevel(), player, ClipContext.Fluid.ANY));
				return ((BlockItem) torch.getItem()).place(icontext);
			}
		}
		return super.useOn(context);
	}

	/** Sneak + use cycles single / 3x3 / 5x5. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player.isShiftKeyDown()) {
			final ItemStack	stack	= player.getItemInHand(hand);
			final int		mode	= (getMode(stack) + 1) % 3;
			ItemNbt.update(stack, t -> t.putInt("mode", mode));
			player.sendOverlayMessage(Component.literal("Mode: " + (mode == 0 ? "Single" : mode == 1 ? "3x3" : "5x5")));
		}
		return super.use(level, player, hand);
	}

	@Override
	public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, Player player) {
		if (BREAKING_AREA.get())
			return false; // one of our own extra blocks
		if (isAlmostBroken(itemstack))
			return true;

		final Level		level		= player.level();
		final boolean	server		= !level.isClientSide();
		final boolean	sneaking	= player.isShiftKeyDown() || level.getBlockState(pos).getDestroySpeed(level, pos) <= 0;
		if (server)
			setSneaking(itemstack, sneaking);
		if (sneaking || !(player instanceof ServerPlayer sp))
			return false;

		final BlockHitResult raytraceresult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (raytraceresult.getType() != HitResult.Type.BLOCK)
			return false;

		final Direction	sideHit		= raytraceresult.getDirection();
		final int		breakRadius	= getMode(itemstack);
		final int		breakDepth	= 0;
		int				xRange		= breakRadius;
		int				yRange		= breakRadius;
		int				zRange		= breakDepth;
		switch (sideHit) {
		case DOWN, UP -> {
			yRange = breakDepth;
			zRange = breakRadius;
		}
		case NORTH, SOUTH -> {
			xRange = breakRadius;
			zRange = breakDepth;
		}
		case WEST, EAST -> {
			xRange = breakDepth;
			zRange = breakRadius;
		}
		}

		BREAKING_AREA.set(true);
		try {
			for (final BlockPos p : BlockPos.betweenClosed(pos.offset(-xRange, -yRange, -zRange), pos.offset(xRange, yRange, zRange))) {
				if (isAlmostBroken(itemstack))
					break;
				if (!p.equals(pos))
					this.breakExtraBlock(sp, p.immutable());
			}
		} finally {
			BREAKING_AREA.set(false);
		}
		return false;
	}

	/** Breaks one extra block as if the player mined it (events, protection, drops, xp, tool damage). */
	private void breakExtraBlock(ServerPlayer player, BlockPos blockPos) {
		final Level level = player.level();
		if (level.isEmptyBlock(blockPos))
			return;
		final BlockState blockstate = level.getBlockState(blockPos);
		if (blockstate.getDestroySpeed(level, blockPos) < 0)
			return;
		// the client only predicted the centre block: show the break effect of this one to the player as well
		player.connection.send(new ClientboundLevelEventPacket(2001, blockPos, Block.getId(blockstate), false));
		player.gameMode.destroyBlock(blockPos);
	}

	/** Takes 1 durability per block but never breaks: it stops at 1 durability left. */
	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entityLiving) {
		if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F && !isAlmostBroken(stack))
			stack.hurtAndBreak(1, entityLiving, EquipmentSlot.MAINHAND);
		return true;
	}

	@Override
	public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
		return false;
	}
}
