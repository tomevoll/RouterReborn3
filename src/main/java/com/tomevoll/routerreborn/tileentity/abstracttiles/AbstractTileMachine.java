package com.tomevoll.routerreborn.tileentity.abstracttiles;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.blocks.AbstractBlockMachine;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import com.tomevoll.routerreborn.util.EnergyStorageEX;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

/**
 * Powered single-process machine (furnace, generator): slot inventory, Forge energy, a process timer and the RUNNING
 * block state. Subclasses implement {@link #onPrepareProcessStart()}, {@link #onProcessBegin()} and
 * {@link #onProcessComplete()}. The GUI modules read the timer with {@link #getProgress()}/{@link #getTotalProgress()}
 * and the energy through the {@link ForgeCapabilities#ENERGY} capability / {@link #getEnergyStorage()}.
 */
public abstract class AbstractTileMachine extends AbstractGuiTile implements TickableTile, WorldlyContainer {
	public enum ENERGY_TYPE {
		CONSUMER, PRODUCER, STORAGE
	}

	/** Spawns the experience for {@code craftedAmount} items worth {@code experience} each (like the vanilla furnace). */
	private static void createExperience(ServerLevel level, Vec3 pos, int craftedAmount, float experience) {
		int			i	= Mth.floor(craftedAmount * experience);
		final float	f	= Mth.frac(craftedAmount * experience);
		if (f != 0.0F && Math.random() < f)
			++i;
		ExperienceOrb.award(level, pos, i);
	}

	private static <T extends AbstractCookingRecipe> Optional<RecipeHolder<? extends AbstractCookingRecipe>> findRecipe(ServerLevel level, RecipeType<T> type, ItemStack stack) {
		return level.recipeAccess().getRecipeFor(type, new SingleRecipeInput(stack), level).map(h -> h);
	}

	protected boolean												dirtyFlag		= false;
	protected final LazyOptional<IEnergyStorage>					energyStorage;
	protected final LazyOptional<IItemHandlerModifiable>[]			handlers		= SidedInvWrapper.create(this, Direction.values());
	protected boolean												isProcessing	= true;
	private boolean													justLoaded		= false;
	boolean															outofpower		= false;
	protected boolean												processingFlag	= this.isProcessing;
	protected @Nullable RecipeHolder<? extends AbstractCookingRecipe>	processingRecipe;
	protected int													processingTime;
	protected int													processingTimeTotal;
	protected final @Nullable RecipeType<? extends AbstractCookingRecipe>	recipeType;
	protected final int												rfCapacity;
	protected final int												rfMaxTransfer;
	protected final EnergyStorageEX									rfStorage;
	protected final int												rfTick;
	protected final ENERGY_TYPE										rfType;
	protected final NonNullList<ItemStack>							slots;
	protected float													xp				= 0;

	public AbstractTileMachine(BlockEntityType<?> type, BlockPos pos, BlockState state, @Nullable RecipeType<? extends AbstractCookingRecipe> recipeType, int slotSize, int rfMaxTransfer,
			int rfStorage, ENERGY_TYPE rfType, int rfTick) {
		super(type, pos, state);
		this.recipeType = recipeType;
		this.slots = NonNullList.withSize(slotSize, ItemStack.EMPTY);
		this.rfType = rfType;
		this.rfTick = rfTick;
		this.rfCapacity = rfStorage;
		this.rfMaxTransfer = rfMaxTransfer;
		this.rfStorage = new EnergyStorageEX(this.rfCapacity, rfType == ENERGY_TYPE.STORAGE || rfType == ENERGY_TYPE.CONSUMER ? rfMaxTransfer : 0,
				rfType == ENERGY_TYPE.STORAGE || rfType == ENERGY_TYPE.PRODUCER ? rfMaxTransfer : 0);
		this.energyStorage = LazyOptional.of(() -> this.rfStorage);
	}

	// ---- recipes / xp ----------------------------------------------------------------------------------------

	/** Cooking recipe of {@link #recipeType} for the stack (server only; empty on the client). */
	protected Optional<RecipeHolder<? extends AbstractCookingRecipe>> findRecipe(ItemStack stack) {
		if (this.recipeType == null || stack.isEmpty() || !(this.level instanceof ServerLevel sl))
			return Optional.empty();
		return findRecipe(sl, this.recipeType, stack);
	}

	/** Called by the output slot when the player takes {@code count} smelted items. */
	public void giveXP(Player player, int count) {
		if (player.level() instanceof ServerLevel sl)
			createExperience(sl, player.position(), count, this.xp);
	}

	// ---- energy / progress (read by the GUI modules) ----------------------------------------------------------

	public EnergyStorageEX getEnergyStorage() {
		return this.rfStorage;
	}

	public int getEnergyStored() {
		return this.rfStorage.getEnergyStored();
	}

	public int getMaxEnergyStored() {
		return this.rfStorage.getMaxEnergyStored();
	}

	public int getProgress() {
		return this.processingTime == 0 ? -1 : this.processingTime;
	}

	public int getTotalProgress() {
		return this.processingTimeTotal == 0 ? -1 : this.processingTimeTotal;
	}

	public void setProgress(int val) {
		this.processingTime = val;
	}

	public void setTotalProgress(int val) {
		this.processingTimeTotal = val;
	}

	protected boolean hasEnergy() {
		if (this.rfType == ENERGY_TYPE.PRODUCER)
			return true;
		return this.rfStorage.getEnergyStored() >= this.rfTick;
	}

	// ---- capabilities ----------------------------------------------------------------------------------------

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
		if (!this.isRemoved()) {
			if (facing != null && capability == ForgeCapabilities.ITEM_HANDLER)
				return this.handlers[facing.ordinal()].cast();
			if (capability == ForgeCapabilities.ENERGY)
				return this.energyStorage.cast();
		}
		return super.getCapability(capability, facing);
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		for (final LazyOptional<?> handler : this.handlers)
			handler.invalidate();
		this.energyStorage.invalidate();
	}

	// ---- Container / WorldlyContainer ------------------------------------------------------------------------

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return index < this.slots.size();
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemStackIn, @Nullable Direction direction) {
		if (index >= this.slots.size())
			return false;
		return this.canPlaceItem(index, itemStackIn);
	}

	@Override
	public void clearContent() {
		this.slots.clear();
	}

	@Override
	public ItemStack removeItem(int index, int count) {
		return ContainerHelper.removeItem(this.slots, index, count);
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		return ContainerHelper.takeItem(this.slots, index);
	}

	@Override
	public abstract void dropExtraItems();

	@Override
	public int getContainerSize() {
		return this.slots.size();
	}

	@Override
	public ItemStack getItem(int index) {
		return this.slots.get(index);
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		this.slots.set(index, stack);
		if (stack.getCount() > this.getMaxStackSize())
			stack.setCount(this.getMaxStackSize());
	}

	@Override
	public boolean isEmpty() {
		for (final ItemStack itemstack : this.slots)
			if (!itemstack.isEmpty())
				return false;
		return true;
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		return true;
	}

	// ---- processing ------------------------------------------------------------------------------------------

	@Override
	public void onLoad() {
		super.onLoad();
		this.justLoaded = true;
	}

	/** Return TRUE if processing can start. */
	protected abstract boolean onPrepareProcessStart();

	/** Set processingFlag to true to start running the machine. Set dirtyFlag if you do any changes that need to be saved. */
	protected abstract void onProcessBegin();

	/** Set dirtyFlag if you do any changes that need to be saved. */
	protected abstract void onProcessComplete();

	@Override
	public void tick() {
		if (this.level == null)
			return;
		if (!this.level.isClientSide())
			this.tickServer();
		else
			this.tickClient();
	}

	protected void tickClient() {
	}

	private void setRunning(boolean running) {
		final BlockState s = this.level.getBlockState(this.worldPosition);
		if (s.hasProperty(AbstractBlockMachine.RUNNING) && s.getValue(AbstractBlockMachine.RUNNING) != running)
			this.level.setBlock(this.worldPosition, s.setValue(AbstractBlockMachine.RUNNING, running), 3);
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
					this.setRunning(true);
					this.dirtyFlag = true;
				}

				++this.processingTime;
				if (this.rfType == ENERGY_TYPE.CONSUMER)
					this.rfStorage.useEnergyUnchecked(this.rfTick);
				else if (this.rfType == ENERGY_TYPE.PRODUCER)
					this.rfStorage.addEnergyUnchecked(this.rfTick);

				// bugfix for debugging, causes ++cooktime to trigger twice
				if (this.processingTime > this.processingTimeTotal)
					this.processingTime = this.processingTimeTotal;

				// Process complete, handle output and reset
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
			this.setRunning(false);
			this.outofpower = true;
			this.dirtyFlag = true;
		}

		if (this.isProcessing != this.processingFlag || this.justLoaded) {
			this.justLoaded = false;
			this.dirtyFlag = true;

			if (this.hasEnergy())
				this.outofpower = false;

			this.isProcessing = this.processingFlag;
			this.setRunning(this.isProcessing);
		}

		if (this.dirtyFlag)
			this.setChanged();
	}

	// ---- save / load -----------------------------------------------------------------------------------------

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		for (int i = 0; i < this.slots.size(); i++)
			this.slots.set(i, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(in, this.slots);
		this.processingTime = in.getIntOr("processingTime", 0);
		this.processingTimeTotal = in.getIntOr("processingTimeTotal", 0);
		this.isProcessing = in.getBooleanOr("isProcessing", false);
		this.rfStorage.readNBT(in);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putInt("processingTime", this.processingTime);
		out.putInt("processingTimeTotal", this.processingTimeTotal);
		ContainerHelper.saveAllItems(out, this.slots);
		out.putBoolean("isProcessing", this.isProcessing);
		this.rfStorage.writeNBT(out);
	}
}
