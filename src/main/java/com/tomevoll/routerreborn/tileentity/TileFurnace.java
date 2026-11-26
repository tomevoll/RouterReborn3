package com.tomevoll.routerreborn.tileentity;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.ModuleProcess;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

/** Electric furnace: smelts slot 0 into slot 1; the item being smelted is moved to the hidden slot 2. */
public class TileFurnace extends AbstractTileMachine {

	private static final int[]	bottomSlot		= new int[] { 1 };
	private static final int[]	sideSlot		= new int[] { 0, 1 };
	private static final int[]	topSlot			= new int[] { 0, 1 };

	private static final int	INPUT_SLOT		= 0;
	private static final int	OUTPUT_SLOT		= 1;
	private static final int	PROCESS_SLOT	= 2;

	public TileFurnace(BlockPos pos, BlockState state) {
		super(ModBlocks.FURNACE_TILE.get(), pos, state, RecipeType.SMELTING, 3, 200, 20000, ENERGY_TYPE.CONSUMER, 40);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return true;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemStackIn, @Nullable Direction direction) {
		if (index == PROCESS_SLOT)
			return false;
		return this.canPlaceItem(index, itemStackIn);
	}

	private ItemStack getResult(@Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe, ItemStack input) {
		return recipe == null || input.isEmpty() ? ItemStack.EMPTY : recipe.value().assemble(new SingleRecipeInput(input));
	}

	private boolean canProcess(@Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe, ItemStack input) {
		if (recipe == null || input.isEmpty())
			return false;
		final ItemStack result = this.getResult(recipe, input);
		if (result.isEmpty())
			return false;
		final ItemStack output = this.slots.get(OUTPUT_SLOT);
		if (output.isEmpty())
			return true;
		if (!ItemStack.isSameItemSameComponents(output, result))
			return false;
		return output.getCount() + result.getCount() <= Math.min(this.getMaxStackSize(), output.getMaxStackSize());
	}

	private void craftResult(@Nullable RecipeHolder<? extends AbstractCookingRecipe> recipe) {
		final ItemStack input = this.slots.get(PROCESS_SLOT);
		if (this.canProcess(recipe, input)) {
			final ItemStack	result	= this.getResult(recipe, input);
			final ItemStack	output	= this.slots.get(OUTPUT_SLOT);
			if (output.isEmpty())
				this.slots.set(OUTPUT_SLOT, result.copy());
			else if (output.getItem() == result.getItem())
				output.grow(result.getCount());
			this.slots.set(PROCESS_SLOT, ItemStack.EMPTY);
		}
	}

	@Override
	public void dropExtraItems() {
		if (this.level != null && !this.slots.get(PROCESS_SLOT).isEmpty())
			Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.slots.get(PROCESS_SLOT));
	}

	@Override
	public int getContainerSize() {
		return this.slots.size() - 1; // dont show processing slot
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return switch (side) {
		case UP -> topSlot;
		case DOWN -> bottomSlot;
		default -> sideSlot;
		};
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		if (index == INPUT_SLOT)
			// the furnace-input property set is available on both sides (the full recipe manager only on the server)
			return this.level != null && this.level.recipeAccess().propertySet(RecipePropertySet.FURNACE_INPUT).test(stack);
		return index != OUTPUT_SLOT;
	}

	@Override
	public void onLoad() {
		this.reloadRecipe();
		super.onLoad();
	}

	@Override
	protected boolean onPrepareProcessStart() {
		final ItemStack input = this.slots.get(INPUT_SLOT);
		if (this.slots.get(PROCESS_SLOT).isEmpty() && !input.isEmpty()) {
			final RecipeHolder<? extends AbstractCookingRecipe> irecipe = this.findRecipe(input).orElse(null);
			if (this.canProcess(irecipe, input)) {
				this.xp = irecipe.value().experience();
				this.processingTimeTotal = (int) Math.floor(irecipe.value().cookingTime() * 0.8f);
				this.processingTime = 0;
				this.slots.set(PROCESS_SLOT, input.split(1));
				this.processingRecipe = irecipe;
				this.dirtyFlag = true;
				return true;
			}
		}
		return false;
	}

	@Override
	protected void onProcessBegin() {
		this.processingFlag = !this.slots.get(PROCESS_SLOT).isEmpty() && this.processingRecipe != null;
	}

	@Override
	protected void onProcessComplete() {
		this.craftResult(this.processingRecipe);
		this.slots.set(PROCESS_SLOT, ItemStack.EMPTY);
		this.processingRecipe = null;
		this.dirtyFlag = true;
	}

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		modules.add(new ModuleProcess(null));
	}

	/** The item being smelted was already taken from the input slot, so look its recipe up again after loading. */
	private void reloadRecipe() {
		if (this.processingRecipe == null && !this.slots.get(PROCESS_SLOT).isEmpty()) {
			this.processingRecipe = this.findRecipe(this.slots.get(PROCESS_SLOT)).orElse(null);
			if (this.processingRecipe != null)
				this.xp = this.processingRecipe.value().experience();
		}
	}
}
