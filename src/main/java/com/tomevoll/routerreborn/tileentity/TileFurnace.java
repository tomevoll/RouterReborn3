package com.tomevoll.routerreborn.tileentity;

import javax.annotation.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.ModuleProcessClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleProcessServer;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class TileFurnace extends AbstractTileMachine {

	private static final int[]	bottomSlot		= new int[] { 1 };
	private static final int[]	sideSlot		= new int[] { 0, 1 };
	private static final int[]	topSlot			= new int[] { 0, 1 };

	private final int			INPUT_SLOT		= 0;
	private final int			OUTPUT_SLOT		= 1;
	private final int			PROCESS_SLOT	= 2;

	public TileFurnace() {
		super(ModBlocks.FURNACE_TILE, RecipeType.SMELTING, 3, 200, 20000, ENERGY_TYPE.CONSUMER, 40);
		// getEnergyStorage().setEnergyStoredUnchecked(20000);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {

		return true; // index != PROCESS_SLOT;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemStackIn, @Nullable Direction direction) {

		if (index == this.PROCESS_SLOT)
			return false;
		return this.canPlaceItem(index, itemStackIn);
	}

	private boolean canProcess(@Nullable Recipe<?> recipe) {
		if ((!this.slots.get(this.INPUT_SLOT).isEmpty() || !this.slots.get(this.PROCESS_SLOT).isEmpty()) && recipe != null) {
			final ItemStack itemstack = recipe.getResultItem();
			if (itemstack.isEmpty())
				return false;
			else {
				final ItemStack itemstack1 = this.slots.get(this.OUTPUT_SLOT);
				if (itemstack1.isEmpty())
					return true;
				else if (!itemstack1.sameItem(itemstack))
					return false;
				else if (itemstack1.getCount() + itemstack.getCount() <= this.getMaxStackSize() && itemstack1.getCount() + itemstack.getCount() <= itemstack1.getMaxStackSize())
					return true;
				else
					return itemstack1.getCount() + itemstack.getCount() <= itemstack.getMaxStackSize();
			}
		} else
			return false;
	}

	private void craftResult(@Nullable Recipe<?> recipe) {
		if (recipe != null && this.canProcess(recipe)) {

			final ItemStack	result	= recipe.getResultItem();
			final ItemStack	output	= this.slots.get(this.OUTPUT_SLOT);

			if (output.isEmpty())
				this.slots.set(this.OUTPUT_SLOT, result.copy());
			else if (output.getItem() == result.getItem())
				output.grow(result.getCount());

			this.slots.set(this.PROCESS_SLOT, ItemStack.EMPTY);
		}
	}

	@Override
	public ItemStack decrStackSize(int index, int count, int side) {
		return null;
	}

	@Override
	public void dropExtraItems() {
		if (!this.slots.get(this.PROCESS_SLOT).isEmpty())
			Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.slots.get(this.PROCESS_SLOT));
	}

	@Override
	public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> capability, @Nullable Direction facing) {
		if (!this.removed && facing != null && capability == net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
			return this.handlers[facing.getIndex()].cast();
		return super.getCapability(capability, facing);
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
	public int getContainerSize() {
		return this.slots.size() - 1; // dont show processing slot
	}

	@Override
	public int getContainerSize(int side) {
		return 2;
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		switch (side) {
		case UP:
			return topSlot;
		case DOWN:
			return bottomSlot;

		default:
			return sideSlot;
		}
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
	public boolean canPlaceItem(int index, ItemStack stack) {

		if (index == 0) {
			final SimpleContainer		fake	= new SimpleContainer(stack.copy());

			@SuppressWarnings("unchecked")
			final Recipe<?>	irecipe	= this.level.getRecipeManager().getRecipe((RecipeType<AbstractCookingRecipe>) this.recipeType, fake, this.level).orElse(null);

			return irecipe != null;

		}

		return index != this.OUTPUT_SLOT;

	}

	@Override
	public void setChanged(int side) {
	}

	@Override
	public void onLoad() {
		this.reloadRecipe();
		super.onLoad();
	}

	@Override
	protected boolean onPrepareProcessStart() {
		final ItemStack input = this.slots.get(this.INPUT_SLOT);
		if (this.slots.get(this.PROCESS_SLOT).isEmpty() && !input.isEmpty()) {

			@SuppressWarnings("unchecked")
			final Recipe<?> irecipe = this.level.getRecipeManager().getRecipe((RecipeType<AbstractCookingRecipe>) this.recipeType, this, this.level).orElse(null);
			if (this.canProcess(irecipe)) {
				this.xp = ((AbstractCookingRecipe) irecipe).getExperience();
				this.processingTimeTotal = (int) Math.floor(this.getCookingTime() * 0.8f);
				this.processingTime = 0;
				this.slots.set(this.PROCESS_SLOT, input.split(1));
				this.processingRecipe = irecipe;

				this.dirtyFlag = true;
				return true;
			}
		}

		return false;
	}

	@Override
	protected void onProcessBegin() {
		if (!this.slots.get(this.PROCESS_SLOT).isEmpty() && this.processingRecipe != null)
			this.processingFlag = true;
		else if (this.slots.get(this.PROCESS_SLOT).isEmpty() || this.processingRecipe == null)
			this.processingFlag = false;
	}

	@Override
	protected void onProcessComplete() {
		this.craftResult(this.processingRecipe);
		this.slots.set(this.PROCESS_SLOT, ItemStack.EMPTY);

		this.processingRecipe = null;
		this.dirtyFlag = true;
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void registerClientModules(GuiContainerBase container, Direction dir) {
		container.registerModule(new ModuleProcessClient(null));
		// container.registerModule(new TestModuleClient());
	}

	@Override
	public void registerServerModules(GuiContainerBase container, Direction dir) {
		container.registerModule(new ModuleProcessServer(null));
		// container.registerModule(new TestModuleServer());
	}

	@SuppressWarnings("unchecked")
	private void reloadRecipe() {
		// ugly workaround since we "eat" the item as soon as the smelting start, and recipes look in slot 0 that could be empty or contain a different item
		if (this.processingRecipe == null && !this.slots.get(this.PROCESS_SLOT).isEmpty()) {
			final ItemStack slot0 = this.slots.get(this.INPUT_SLOT).copy();
			this.slots.set(this.INPUT_SLOT, this.slots.get(this.PROCESS_SLOT).copy());
			this.processingRecipe = this.level.getRecipeManager().getRecipe((RecipeType<AbstractCookingRecipe>) this.recipeType, this, this.level).orElse(null);
			this.xp = ((AbstractCookingRecipe) this.processingRecipe).getExperience();
			this.slots.set(this.INPUT_SLOT, slot0);
		}

	}

	@Override
	public ItemStack removeItemNoUpdate(int index, int side) {
		return null;
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
	}

	@Override
	public void setValue(int id, int value, int side) {
	}

}
