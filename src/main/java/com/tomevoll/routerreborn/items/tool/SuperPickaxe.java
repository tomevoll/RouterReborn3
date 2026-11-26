package com.tomevoll.routerreborn.items.tool;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Multimap;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.ToolType;

public class SuperPickaxe extends DiggerItem {

    private int                     pickaxe_mode;
    private static final Set<Block> EFFECTIVE_ON             = ImmutableSet
            .of(Blocks.ACTIVATOR_RAIL, Blocks.COAL_ORE, Blocks.COBBLESTONE, Blocks.DETECTOR_RAIL, Blocks.DIAMOND_BLOCK, Blocks.DIAMOND_ORE, Blocks.POWERED_RAIL, Blocks.GOLD_BLOCK, Blocks.GOLD_ORE, Blocks.NETHER_GOLD_ORE, Blocks.ICE, Blocks.IRON_BLOCK, Blocks.IRON_ORE, Blocks.LAPIS_BLOCK, Blocks.LAPIS_ORE, Blocks.MOSSY_COBBLESTONE, Blocks.NETHERRACK, Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.RAIL, Blocks.REDSTONE_ORE, Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE, Blocks.CUT_RED_SANDSTONE, Blocks.RED_SANDSTONE, Blocks.STONE, Blocks.GRANITE, Blocks.POLISHED_GRANITE, Blocks.DIORITE, Blocks.POLISHED_DIORITE, Blocks.ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.STONE_SLAB, Blocks.SMOOTH_STONE_SLAB, Blocks.SANDSTONE_SLAB, Blocks.PETRIFIED_OAK_SLAB, Blocks.COBBLESTONE_SLAB, Blocks.BRICK_SLAB, Blocks.STONE_BRICK_SLAB, Blocks.NETHER_BRICK_SLAB, Blocks.QUARTZ_SLAB, Blocks.RED_SANDSTONE_SLAB, Blocks.PURPUR_SLAB, Blocks.SMOOTH_QUARTZ, Blocks.SMOOTH_RED_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_STONE, Blocks.STONE_BUTTON, Blocks.STONE_PRESSURE_PLATE, Blocks.POLISHED_GRANITE_SLAB, Blocks.SMOOTH_RED_SANDSTONE_SLAB, Blocks.MOSSY_STONE_BRICK_SLAB, Blocks.POLISHED_DIORITE_SLAB, Blocks.MOSSY_COBBLESTONE_SLAB, Blocks.END_STONE_BRICK_SLAB, Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.SMOOTH_QUARTZ_SLAB, Blocks.GRANITE_SLAB, Blocks.ANDESITE_SLAB, Blocks.RED_NETHER_BRICK_SLAB, Blocks.POLISHED_ANDESITE_SLAB, Blocks.DIORITE_SLAB, Blocks.SHULKER_BOX, Blocks.BLACK_SHULKER_BOX, Blocks.BLUE_SHULKER_BOX, Blocks.BROWN_SHULKER_BOX, Blocks.CYAN_SHULKER_BOX, Blocks.GRAY_SHULKER_BOX, Blocks.GREEN_SHULKER_BOX, Blocks.LIGHT_BLUE_SHULKER_BOX, Blocks.LIGHT_GRAY_SHULKER_BOX, Blocks.LIME_SHULKER_BOX, Blocks.MAGENTA_SHULKER_BOX, Blocks.ORANGE_SHULKER_BOX, Blocks.PINK_SHULKER_BOX, Blocks.PURPLE_SHULKER_BOX, Blocks.RED_SHULKER_BOX, Blocks.WHITE_SHULKER_BOX, Blocks.YELLOW_SHULKER_BOX, Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.PISTON_HEAD, Blocks.CLAY, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.FARMLAND, Blocks.GRASS_BLOCK, Blocks.GRAVEL, Blocks.MYCELIUM, Blocks.SAND, Blocks.RED_SAND, Blocks.SNOW_BLOCK, Blocks.SNOW, Blocks.SOUL_SAND, Blocks.GRASS_PATH, Blocks.WHITE_CONCRETE_POWDER, Blocks.ORANGE_CONCRETE_POWDER, Blocks.MAGENTA_CONCRETE_POWDER, Blocks.LIGHT_BLUE_CONCRETE_POWDER, Blocks.YELLOW_CONCRETE_POWDER, Blocks.LIME_CONCRETE_POWDER, Blocks.PINK_CONCRETE_POWDER, Blocks.GRAY_CONCRETE_POWDER, Blocks.LIGHT_GRAY_CONCRETE_POWDER, Blocks.CYAN_CONCRETE_POWDER, Blocks.PURPLE_CONCRETE_POWDER, Blocks.BLUE_CONCRETE_POWDER, Blocks.BROWN_CONCRETE_POWDER, Blocks.GREEN_CONCRETE_POWDER, Blocks.RED_CONCRETE_POWDER, Blocks.BLACK_CONCRETE_POWDER, Blocks.SOUL_SOIL);
    private static final UUID       SPRINTING_SPEED_BOOST_ID = UUID.byName("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
    private boolean                 isSneaking;

    /**
     * Check whether this Item can harvest the given Block
     */
    public boolean isCorrectToolForDrops(BlockState blockIn) {
        int i = this.getTier().getLevel();
        if (blockIn.getHarvestTool() == net.minecraftforge.common.ToolType.PICKAXE) {
            return i >= blockIn.getLevel();
        }
        Material material = blockIn.getMaterial();
        return material == Material.STONE || material == Material.METAL || material == Material.ANVIL;
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (stack.getDamageValue() >= stack.getMaxDamage() - 1)
            return true;

        readNBT(stack);
        this.isSneaking = entity.isShiftKeyDown();
        fillDefaultJigsawNBT(stack);

        return false;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {

        return super.onItemUseFirst(stack, context);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!context.getPlayer().isShiftKeyDown()) {
            int slot = context.getPlayer().inventory.findSlotMatchingUnusedItem(Items.TORCH.getDefaultInstance());
            if (slot > -1) {
                ItemStack           torch    = context.getPlayer().inventory.getItem(slot);

                BlockPlaceContext icontext = new BlockPlaceContext(context.getPlayer(), context.getHand(), torch, getPlayerPOVHitResult(context.getLevel(), context.getPlayer(), ClipContext.FluidMode.ANY));

                return ((BlockItem) torch.getItem()).place(icontext);// .onUseTick(context.getLevel(),context.getPlayer(),1);

            }
        }
        return super.useOn(context);
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return stack.getDamageValue() > 0;
    }

    public float getDestroySpeed(ItemStack stack, BlockState state) {
        readNBT(stack);
        Material material = state.getMaterial();

        float    blocks   = pickaxe_mode == 0 || this.isSneaking ? 1 : pickaxe_mode == 1 ? 3 : 6;

        return (material != Material.METAL && material != Material.ANVIL && material != Material.STONE ? super.getDestroySpeed(stack, state) : this.speed) / blocks;
    }

    private final Multimap<Attribute, AttributeModifier> toolAttributes;

    public SuperPickaxe(Tier tier, int attackDamageIn, float attackSpeedIn, Properties builder) {
        super((float) attackDamageIn, attackSpeedIn, tier, EFFECTIVE_ON, builder.addToolType(net.minecraftforge.common.ToolType.PICKAXE, tier.getLevel()).addToolType(ToolType.SHOVEL, tier.getLevel()));
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder2 = ImmutableMultimap.builder();
        builder2.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Tool modifier", (double) attackDamageIn, AttributeModifier.Operation.ADDITION));
        builder2.put(Attributes.ATTACK_SPEED, new AttributeModifier(ATTACK_SPEED_MODIFIER, "Tool modifier", (double) attackSpeedIn, AttributeModifier.Operation.ADDITION));
        builder2.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(SPRINTING_SPEED_BOOST_ID, "Sprinting speed boost", (double) 0.4F, AttributeModifier.Operation.MULTIPLY_BASE));
        this.defaultModifiers = builder2.build();
    }

    @Override
    public int getEnchantmentValue() {
        return super.getEnchantmentValue();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot equipmentSlot) {
        return equipmentSlot == EquipmentSlot.MAINHAND ? this.defaultModifiers : super.getAttributeModifiers(equipmentSlot);

    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level worldIn, Player playerIn, InteractionHand handIn) {
        if (worldIn.isClientSide)
            return super.use(worldIn, playerIn, handIn);

        if (playerIn.isShiftKeyDown()) {
            readNBT(playerIn.getItemInHand(handIn));
            if (this.pickaxe_mode == 0)
                this.pickaxe_mode = 1;
            else if (this.pickaxe_mode == 1)
                this.pickaxe_mode = 2;
            else
                this.pickaxe_mode = 0;
            fillDefaultJigsawNBT(playerIn.getItemInHand(handIn));
            TranslatableComponent text = new TranslatableComponent("Mode: " + (this.pickaxe_mode == 0 ? "Single" : this.pickaxe_mode == 1 ? "3x3" : "5x5"));
            // text.append(playerIn.getItemInHand(handIn).getDisplayName());

            playerIn.displayClientMessage(text, true);
        }
        return super.use(worldIn, playerIn, handIn);
    }

    @Override
    public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, Player player) {

        // if (player.level.isClientSide)
        // return super.onBlockStartBreak(itemstack, pos, player);

        if (itemstack.getDamageValue() >= itemstack.getMaxDamage() - 1)
            return true;
        readNBT(itemstack);

        final BlockHitResult raytraceresult = getPlayerPOVHitResult(player.level, player, ClipContext.FluidMode.ANY);

        if (player.isShiftKeyDown()) {
            this.isSneaking = true;
            if (!player.level.isClientSide)
                fillDefaultJigsawNBT(itemstack);
            return super.onBlockStartBreak(itemstack, pos, player);

        } else {
            this.isSneaking = false;
            if (!player.level.isClientSide)
                fillDefaultJigsawNBT(itemstack);
        }

        BlockState state = player.level.getBlockState(pos);

        if (state.getDestroySpeed(player.level, pos) <= 0) {
            this.isSneaking = true;
            if (!player.level.isClientSide)
                fillDefaultJigsawNBT(itemstack);
            return super.onBlockStartBreak(itemstack, pos, player);
        }

        if (raytraceresult.getType() != HitResult.Type.BLOCK)
            return super.onBlockStartBreak(itemstack, pos, player);

        Direction sideHit     = raytraceresult.getFace();// mop.hit.sideHit;
        // int sideHit = Minecraft.getMinecraft().hitResult.sideHit;

        int       breakRadius = pickaxe_mode;
        int       breakDepth  = 0;
        // we successfully destroyed a block. time to do AOE!
        int       xRange      = breakRadius;
        int       yRange      = breakRadius;

        int       zRange      = breakDepth;
        switch (sideHit) {
        case DOWN:
        case UP:
            yRange = breakDepth;
            zRange = breakRadius;
            break;
        case NORTH:
        case SOUTH:
            xRange = breakRadius;
            zRange = breakDepth;
            break;
        case WEST:
        case EAST:
            xRange = breakDepth;
            zRange = breakRadius;
            break;
        }

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        BlockPos.betweenClosedStream(pos.subtract(new Vec3i(xRange, yRange, zRange)), pos.add(new Vec3i(xRange, yRange, zRange))).filter(arePos -> !arePos.equals(pos)).forEach((arePos) -> {
            if (!arePos.equals(pos)) {
                if (itemstack.getDamageValue() >= itemstack.getMaxDamage() - 1)
                    return;

                if (!super.onBlockStartBreak(itemstack, arePos, player)) {

                    player.level.levelEvent(player, 2001, pos, Block.getId(player.level.getBlockState(pos)));
                    if (!player.level.isClientSide)
                        breakExtraBlock(player.level, arePos, sideHit, player, x, y, z, itemstack, InteractionHand.MAIN_HAND);

                }

            }

        });

        /*
         * for (int xPos = x - xRange; xPos <= x + xRange; xPos++) for (int yPos = y - yRange; yPos <= y + yRange; yPos++) for (int zPos = z - zRange; zPos <= z + zRange; zPos++) { // don't break the originally already broken block, duh if
         * (xPos == x && yPos == y && zPos == z) continue; if (itemstack.getDamageValue() >= itemstack.getMaxDamage() - 1) return true;
         * 
         * if (!super.onBlockStartBreak(itemstack, new BlockPos(xPos, yPos, zPos), player)) breakExtraBlock(player.level, new BlockPos(xPos, yPos, zPos), sideHit, player, x, y, z, itemstack, InteractionHand.MAIN_HAND); }
         */
        return super.onBlockStartBreak(itemstack, pos, player);
    }

    private void breakExtraBlock(Level world, BlockPos blockPos, Direction sideHit, Player player, int x, int y, int z, ItemStack stack, InteractionHand handIn) {

        ServerPlayerGameMode manager = ((ServerPlayer) player).gameMode;

        if (world.isEmptyBlock(blockPos))
            return;

        BlockState blockstate = world.getBlockState(blockPos);
        BlockEntity tileentity = world.getBlockEntity(blockPos);
        Block      block      = blockstate.getBlock();
        if ((block instanceof CommandBlock || block instanceof StructureBlock || block instanceof JigsawBlock) && !player.canUseGameMasterBlocks()) {
            world.sendBlockUpdated(blockPos, blockstate, blockstate, 3);
            return;
        } else if (player.blockActionRestricted(world, blockPos, manager.getGameModeForPlayer())) {
            return;
        } else {
            if (manager.isCreative()) {
                removeBlock(blockPos, false, world, player);
                return;
            } else {

                float refStrength = blockstate.getDestroySpeed(world, blockPos);
                if (refStrength < 0)
                    return;

                int exp = net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(world, manager.getGameModeForPlayer(), (ServerPlayer) player, blockPos);
                if (exp == -1) {
                    return;
                }

                ItemStack itemstack  = stack;
                ItemStack itemstack1 = itemstack.copy();
                boolean   flag1      = blockstate.isCorrectToolForDrops(world, blockPos, player); // previously player.hasCorrectToolForDrops(blockstate)
                itemstack.mineBlock(world, blockstate, blockPos, player);
                if (itemstack.isEmpty() && !itemstack1.isEmpty())
                    net.minecraftforge.event.ForgeEventFactory.onPlayerDestroyItem(player, itemstack1, handIn);
                boolean flag = removeBlock(blockPos, flag1, world, player);

                if (flag && flag1) {
                    block.playerDestroy(world, player, blockPos, blockstate, tileentity, itemstack1);
                }

                if (flag && exp > 0)
                    blockstate.getBlock().popExperience((ServerLevel) world, blockPos, exp);

                if (flag)
                    mineBlock(stack, world, blockstate, blockPos, player);
                return;
            }
        }

        /*
         * final BlockState iblockstate = world.getBlockState(blockPos); if(world.isEmptyBlock(blockPos)) return;
         * 
         * if(!iblockstate.isCorrectToolForDrops(world,blockPos,player)) return;
         * 
         * int exp = net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(world, player.getServer().getGameModeForPlayer(), (ServerPlayer) player, blockPos); if (exp == -1) { return; }
         * 
         * 
         * final boolean flag = iblockstate.getBlock().removedByPlayer(iblockstate, world, blockPos, player, true, iblockstate.getFluidState());
         * 
         * if (flag) iblockstate.getBlock().playerDestroy(world,player,blockPos,iblockstate,world.getBlockEntity(blockPos),stack);// .destroy(world, blockPos, iblockstate);
         */
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level worldIn, BlockState state, BlockPos pos, LivingEntity entityLiving) {
        if (!worldIn.isClientSide && state.getDestroySpeed(worldIn, pos) != 0.0F) {
            if (stack.getMaxDamage() - 1 == stack.getDamageValue()) {
                entityLiving.broadcastBreakEvent(EquipmentSlot.MAINHAND);
            } else {
                stack.hurtAndBreak(1, entityLiving, (entity) -> {
                });

                // worldIn.levelEvent((Player) entityLiving, 2001, pos, Block.getId(state));
            }
        }

        return true;
    }

    private boolean removeBlock(BlockPos p_180235_1_, boolean canHarvest, Level world, Player player) {
        BlockState state   = world.getBlockState(p_180235_1_);
        boolean    removed = state.removedByPlayer(world, p_180235_1_, player, canHarvest, world.getFluidState(p_180235_1_));
        if (removed)
            state.getBlock().destroy(world, p_180235_1_, state);
        return removed;
    }

    private void readNBT(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        if (nbt == null) {
            nbt = new CompoundTag();
            nbt.putInt("mode", 0);
            nbt.putBoolean("sneaking", false);
            stack.setTag(nbt);
            this.pickaxe_mode = 0;
            this.isSneaking = false;
        } else {
            this.isSneaking = nbt.getBoolean("sneaking");

            this.pickaxe_mode = nbt.getInt("mode");
        }

    }

    private void fillDefaultJigsawNBT(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        if (nbt == null) {
            nbt = new CompoundTag();
        }
        nbt.putInt("mode", this.pickaxe_mode);
        nbt.putBoolean("sneaking", this.isSneaking);
        stack.setTag(nbt);
    }

    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level worldIn, List<Component> tooltip, TooltipFlag flagIn) {

        // tooltip.add(iformattabletextcomponent1);
        super.appendHoverText(stack, worldIn, tooltip, flagIn);
    }

}
