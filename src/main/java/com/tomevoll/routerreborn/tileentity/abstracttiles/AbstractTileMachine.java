package com.tomevoll.routerreborn.tileentity.abstracttiles;

import javax.annotation.Nullable;

import com.tomevoll.routerreborn.blocks.AbstractBlockMachine;
import com.tomevoll.routerreborn.util.EnergyStorageEX;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.nbt.CompoundTag;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

public abstract class AbstractTileMachine extends AbstractGuiTile implements TickableTile, WorldlyContainer {
	public enum ENERGY_TYPE {
		CONSUMER, PRODUCER, STORAGE
	}

	private static void createExperience(Level world, Vec3 pos, int craftedAmount, float experience) {
		int			i	= Mth.floor(craftedAmount * experience);
		final float	f	= Mth.frac(craftedAmount * experience);
		if (f != 0.0F && Math.random() < f)
			++i;

		while (i > 0) {
			final int j = ExperienceOrb.getExperienceValue(i);
			i -= j;
			world.cancelRemoveEntity(new ExperienceOrb(world, pos.x, pos.y, pos.z, j));
		}

	}

	protected boolean									dirtyFlag		= false;

	protected LazyOptional<? extends IEnergyStorage>	energyStorage;
	protected LazyOptional<? extends IItemHandler>[]	handlers		= SidedInvWrapper.create(this, Direction.values());
	protected boolean									isProcessing	= true;
	private boolean										justLoaded		= false;
	boolean												outofpower		= false;
	protected boolean									processingFlag	= this.isProcessing;
	protected Recipe<?>								processingRecipe;

	protected int										processingTime;
	protected int										processingTimeTotal;
	protected final RecipeType<?>						recipeType;
	protected int										rfCapacity;
	protected int										rfMaxTransfer;
	// protected EnergyStorage energyStorage;
	protected EnergyStorageEX							rfStorage;
	protected int										rfTick;
	protected ENERGY_TYPE								rfType;

	protected NonNullList<ItemStack>					slots;

	protected float										xp				= 0;

	public AbstractTileMachine(BlockEntityType<?> type, RecipeType<?> recipeType, int slotSize, int rfMaxTransfer, int rfStorage, ENERGY_TYPE rfType, int rfTick) {
		super(type);
		// if(recipeType instanceof AbstractCookingRecipe)
		this.recipeType = recipeType;
		this.slots = NonNullList.withSize(slotSize, ItemStack.EMPTY);
		this.rfType = rfType;
		this.rfTick = rfTick;
		this.rfCapacity = rfStorage;
		this.rfMaxTransfer = rfMaxTransfer;

		this.energyStorage = LazyOptional.of(this::createEnergyHandler);
	}

	/**
	 * Returns true if automation can extract the given item in the given slot from the given side.
	 */
	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return index < this.slots.size();
	}

	/**
	 * Returns true if automation can insert the given item in the given slot from the given side.
	 */
	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemStackIn, @Nullable Direction direction) {
		if (index >= this.slots.size())
			return false;
		return this.canPlaceItem(index, itemStackIn);
	}

	@Override
	public void clear() {
		this.slots.clear();
	}

	private IEnergyStorage createEnergyHandler() {
		if (this.rfStorage == null)
			this.rfStorage = new EnergyStorageEX(this.rfCapacity, (this.rfType == ENERGY_TYPE.STORAGE || this.rfType == ENERGY_TYPE.CONSUMER ? this.rfMaxTransfer : 0), (this.rfType == ENERGY_TYPE.STORAGE
					|| this.rfType == ENERGY_TYPE.PRODUCER ? this.rfMaxTransfer : 0));

		return this.rfStorage;
	}

	/**
	 * Removes up to a specified number of items from an inventory slot and returns them in a new stack.
	 */
	@Override
	public ItemStack decrStackSize(int index, int count) {
		return ContainerHelper.removeItem(this.slots, index, count);
	}

	@Override
	public abstract void dropExtraItems();

	@Override
	public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> capability, @Nullable Direction facing) {

		if (!this.removed && facing != null && capability == net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
			return this.handlers[facing.getIndex()].cast();

		if (!this.removed && capability == net.minecraftforge.energy.CapabilityEnergy.ENERGY)
			return this.energyStorage.cast();

		return super.getCapability(capability, facing);
	}

	@SuppressWarnings("unchecked")
	protected int getCookingTime() {
		return this.level.getRecipeManager().getRecipe((RecipeType<AbstractCookingRecipe>) this.recipeType, this, this.level).optionallyFormat(AbstractCookingRecipe::getCookingTime).orElse(200);
	}

	protected EnergyStorageEX getEnergyStorage() {
		return (EnergyStorageEX) this.energyStorage.orElse(null);
	}

	public int getProgress() {
		return this.processingTime == 0 ? -1 : this.processingTime;
	}

	/**
	 * Returns the number of slots in the inventory.
	 */
	@Override
	public int getContainerSize() {
		return this.slots.size();
	}

	/**
	 * Returns the stack in the given slot.
	 */
	@Override
	public ItemStack getItem(int index) {
		return this.slots.get(index);
	}

	public int getProgress() {
		return this.processingTimeTotal == 0 ? -1 : this.processingTimeTotal;
	}

	public void giveXP(Player player, int count) {
		createExperience(player.level, player.position(), count, this.xp);
	}

	protected boolean hasEnergy() {

		if (this.rfType == ENERGY_TYPE.PRODUCER || this.rfType == ENERGY_TYPE.PRODUCER)
			return true;
		else
			return this.getEnergyStorage().getEnergyStored() >= this.rfTick;
	}

	@Override
	public boolean isEmpty() {
		for (final ItemStack itemstack : this.slots)
			if (!itemstack.isEmpty())
				return false;

		return true;
	}

	/**
	 * Returns true if automation is allowed to insert the given stack (ignoring stack size) into the given slot. For guis use Slot.isItemValid
	 */
	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		return true;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void onLoad() {
		super.onLoad();
		this.justLoaded = true;
	}

	/**
	 * Return TRUE if processing can start.
	 */

	protected abstract boolean onPrepareProcessStart();

	/**
	 * Set processingFlag to true to start running the machine. Set dirtyFlag if you do any changes that need to be saved
	 */
	protected abstract void onProcessBegin();

	/**
	 * Set dirtyFlag if you do any changes that need to be saved
	 */
	protected abstract void onProcessComplete();

	@Override
	public void read(BlockState state, CompoundTag compound) {
		super.read(state, compound);
		this.slots = NonNullList.withSize(this.getContainerSize() + 1, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(compound, this.slots);
		this.processingTime = compound.getInt("processingTime");
		this.processingTimeTotal = compound.getInt("processingTimeTotal");

		this.isProcessing = compound.getBoolean("isProcessing");
		this.getEnergyStorage().readNBT(compound);
	}

	@Override
	public void remove() {
		super.remove();
		for (final LazyOptional<? extends IItemHandler> handler : this.handlers)
			handler.invalidate();
	}

	/**
	 * Removes a stack from the given slot and returns it.
	 */
	@Override
	public ItemStack removeItemNoUpdate(int index) {
		return ContainerHelper.takeItem(this.slots, index);
	}

	/**
	 * Sets the given item stack to the specified slot in the inventory (can be crafting or armor sections).
	 */
	@Override
	public void setItem(int index, ItemStack stack) {
		this.slots.set(index, stack);
		if (stack.getCount() > this.getMaxStackSize())
			stack.setCount(this.getMaxStackSize());
	}

	public void updateProgress(int val) {
		this.processingTime = val;
	}

	public void setTotalProgress(int val) {
		this.processingTimeTotal = val;
	}

	@Override
	public void tick() {
		if (this.hasLevel())
			if (!this.level.isClientSide)
				this.tickServer();
			else
				this.tickClient();
	}

	protected void tickClient() {
	}

	protected void tickServer() {
		this.processingFlag = this.isProcessing;
		this.dirtyFlag = false;

		if (this.hasEnergy()) {
			if (!this.isProcessing) {
				if (this.onPrepareProcessStart())
					this.onProcessBegin();
			} else {
				if (this.outofpower) {
					this.outofpower = false;
					this.level.setBlock(this.worldPosition, this.level.getBlockState(this.worldPosition).setValue(AbstractBlockMachine.RUNNING, true), 3);
					this.dirtyFlag = true;
				}

				++this.processingTime;
				if (this.rfType == ENERGY_TYPE.CONSUMER)
					this.getEnergyStorage().useEnergyUnchecked(this.rfTick);
				else if (this.rfType == ENERGY_TYPE.PRODUCER)
					this.getEnergyStorage().addEnergyUnchecked(this.rfTick);

				// int energystored = getEnergyStorage().getEnergyStored();

				// bugfix for debugging, causes ++cooktime to trigger twice
				if (this.processingTime > this.processingTimeTotal)
					this.processingTime = this.processingTimeTotal;

				// Smelting complete, process output and resets
				if (this.processingTime == this.processingTimeTotal) {
					this.onProcessComplete();
					this.processingTimeTotal = 0;
					this.processingTime = 0;
					if (this.onPrepareProcessStart())
						// without changing blockstate if possible
						this.onProcessBegin();
					else
						this.processingFlag = false;
				}
			}
		} else {
			// processingFlag = false;
			this.level.setBlock(this.worldPosition, this.level.getBlockState(this.worldPosition).setValue(AbstractBlockMachine.RUNNING, false), 3);
			this.outofpower = true;
			this.dirtyFlag = true;
		}

		if (this.isProcessing != this.processingFlag || this.justLoaded) {
			if (this.justLoaded)
				this.justLoaded = false;
			this.dirtyFlag = true;

			if (this.hasEnergy())
				this.outofpower = false;

			this.isProcessing = this.processingFlag;
			this.level.setBlock(this.worldPosition, this.level.getBlockState(this.worldPosition).setValue(AbstractBlockMachine.RUNNING, Boolean.valueOf(this.isProcessing)), 3);
		}

		if (this.dirtyFlag)
			this.setChanged();
	}

	@Override
	public CompoundTag write(CompoundTag compound) {
		super.write(compound);
		compound.putInt("processingTime", this.processingTime);
		compound.putInt("processingTimeTotal", this.processingTimeTotal);
		ContainerHelper.saveAllItems(compound, this.slots);
		// compound.put("processing", processingItem.serializeNBT());
		compound.putBoolean("isProcessing", this.isProcessing);
		compound = this.getEnergyStorage().fillDefaultJigsawNBT(compound);

		return compound;
	}

}
