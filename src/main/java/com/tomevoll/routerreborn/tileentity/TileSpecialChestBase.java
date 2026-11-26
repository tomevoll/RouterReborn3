package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.blocks.BlockChest;
import com.tomevoll.routerreborn.gui.block.ISixSideInventory;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.ModuleChestMainClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleChestMainServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleChestSideClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleChestSideServer;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(value = Dist.CLIENT, _interface = LidBlockEntity.class)

public class TileSpecialChestBase extends AbstractGuiTile implements LidBlockEntity, TickableTile, AbstractContainerMenu, ISixSideInventory {

	public static int func_213976_a(Level p_213976_0_, TileSpecialChestBase p_213976_1_, int p_213976_2_, int p_213976_3_, int p_213976_4_) {
		int i = 0;

		for (final Player playerentity : p_213976_0_.getEntitiesOfClass(Player.class, new AABB(p_213976_2_ - 5.0F, p_213976_3_ - 5.0F, p_213976_4_ - 5.0F, p_213976_2_ + 1 + 5.0F, p_213976_3_ + 1 + 5.0F, p_213976_4_
				+ 1 + 5.0F)))
			if (playerentity.containerMenu instanceof GuiContainerBase) {
				final AbstractContainerMenu iinventory = ((GuiContainerBase) playerentity.containerMenu).getTileInventory();
				if (iinventory == p_213976_1_)
					++i;
			}

		return i;
	}

	// sync with all players in area
	public static int func_213977_a(Level worldIn, TileSpecialChestBase tileIn, int ticksSinceSync, int posX, int posY, int posZ, int playersUsing) {
		if (!worldIn.isClientSide && playersUsing != 0 && (ticksSinceSync + posX + posY + posZ) % 200 == 0)
			playersUsing = func_213976_a(worldIn, tileIn, posX, posY, posZ);
		return playersUsing;
	}

	public static int getOpenCount(BlockGetter reader, BlockPos posIn) {
		final BlockState blockstate = reader.getBlockState(posIn);
		if (blockstate.hasTileEntity()) {
			final BlockEntity tileentity = reader.getBlockEntity(posIn);
			if (tileentity instanceof TileSpecialChest)
				return ((TileSpecialChest) tileentity).openCount;
		}

		return 0;
	}

	protected NonNullList<ItemStack>	items	= NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
	protected float						lidAngle;

	protected int						numPlayersUsing;

	protected float						prevLidAngle;

	private int							ticksSinceSync;

	public TileSpecialChestBase(BlockEntityType<?> type) {
		super(type);
	}

	@Override
	public void clear() {

	}

	@Override
	public void stopOpen(Player player) {
		if (!player.isSpectator()) {
			--this.openCount;
			this.signalOpenCount();
		}

	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
		return new GuiContainerBase(id, this.worldPosition, this.level, inv, this.guiDir);
	}

	@Override
	public ItemStack decrStackSize(int index, int count) {
		return this.items.get(index).split(count);
	}

	@Override
	public ItemStack decrStackSize(int index, int count, int side) {
		return null;
	}

	@Override
	public Component getDisplayName() {
		return new TextComponent("Special Chest");
	}

	@Override
	public int getGuiValueOf(int par, int side) {
		return 0;
	}

	@Override
	public int getMaxStackSize(int side) {
		return 0;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public float getOpenNess(float partialTicks) {
		return Mth.lerp(partialTicks, this.oOpenness, this.openness);
	}

	@Override
	public int getContainerSize() {
		return 27;
	}

	@Override
	public int getContainerSize(int side) {
		return 0;
	}

	@Override
	public ItemStack getItem(int index) {
		return this.items.get(index);
	}

	@Override
	public ItemStack getItem(int index, int side) {
		return null;
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	@Override
	public boolean isEmpty() {
		int i = 0;
		for (final ItemStack itemStack : this.items) {
			i++;
			if (i >= this.getContainerSize())
				break;
			if (!itemStack.isEmpty())
				return false;
		}
		return true;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void setChanged(int side) {
	}

	protected void signalOpenCount() {
		final Block block = this.getBlockState().getBlock();
		if (block instanceof BlockChest) {
			this.level.blockEvent(this.worldPosition, block, 1, this.openCount);
			this.level.updateNeighborsAt(this.worldPosition, block);
		}

	}

	@Override
	public void startOpen(Player player) {
		if (!player.isSpectator()) {
			if (this.openCount < 0)
				this.openCount = 0;

			++this.openCount;
			this.signalOpenCount();
		}

	}

	private void playSound(SoundEvent soundIn) {
		final double	d0	= this.worldPosition.getX() + 0.5D;
		final double	d1	= this.worldPosition.getY() + 0.5D;
		final double	d2	= this.worldPosition.getZ() + 0.5D;

		this.level.playSound(null, d0, d1, d2, soundIn, SoundSource.BLOCKS, 0.5F, this.level.random.nextFloat() * 0.1F + 0.9F);
	}

	/**
	 * See {@link Block#eventReceived} for more information. This must return true serverside before it is called clientside.
	 */
	@Override
	public boolean triggerEvent(int id, int type) {
		if (id == 1) {
			this.openCount = type;
			return true;
		} else
			return super.triggerEvent(id, type);
	}

	@Override
	public void registerClientModules(GuiContainerBase container, Direction dir) {
		if (dir == null)
			container.registerModule(new ModuleChestMainClient(null));
		else
			container.registerModule(new ModuleChestSideClient(dir));
	}

	@Override
	public void registerServerModules(GuiContainerBase container, Direction dir) {
		if (dir == null)
			container.registerModule(new ModuleChestMainServer(null));
		else
			container.registerModule(new ModuleChestSideServer(dir));
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		final ItemStack ret = this.items.get(index).copy();
		this.items.set(index, ItemStack.EMPTY);
		return ret;
	}

	@Override
	public ItemStack removeItemNoUpdate(int index, int side) {
		return null;
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		this.items.set(index, stack);
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
	}

	@Override
	public void setValue(int id, int value, int side) {
	}

	@Override
	public void tick() {
		final int	i	= this.worldPosition.getX();
		final int	j	= this.worldPosition.getY();
		final int	k	= this.worldPosition.getZ();
		++this.tickInterval;
		this.openCount = func_213977_a(this.level, this, this.tickInterval, i, j, k, this.openCount);
		this.oOpenness = this.openness;
		if (this.openCount > 0 && this.openness == 0.0F)
			this.playSound(SoundEvents.CHEST_OPEN);

		if (this.openCount == 0 && this.openness > 0.0F || this.openCount > 0 && this.openness < 1.0F) {
			final float f1 = this.openness;
			if (this.openCount > 0)
				this.openness += 0.1F;
			else
				this.openness -= 0.1F;

			if (this.openness > 1.0F)
				this.openness = 1.0F;

			if (this.openness < 0.5F && f1 >= 0.5F)
				this.playSound(SoundEvents.CHEST_CLOSE);

			if (this.openness < 0.0F)
				this.openness = 0.0F;
		}
	}

}
