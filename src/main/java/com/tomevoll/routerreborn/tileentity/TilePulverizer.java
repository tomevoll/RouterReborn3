package com.tomevoll.routerreborn.tileentity;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.ModuleProcess;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine;
import com.tomevoll.routerreborn.util.PulverizerRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Electric pulverizer (from the 1.9 version): grinds slot 0 into slot 1 using {@link PulverizerRecipes}. Works like the
 * electric furnace: the item being ground is moved to the hidden slot 2. 30 ticks per item (as in 1.9), 40 RF/tick.
 */
public class TilePulverizer extends AbstractTileMachine {

	private static final int[]	bottomSlot		= new int[] { 1 };
	private static final int[]	sideSlot		= new int[] { 0, 1 };

	private static final int	INPUT_SLOT		= 0;
	private static final int	OUTPUT_SLOT		= 1;
	private static final int	PROCESS_SLOT	= 2;
	private static final int	PROCESS_TIME	= 30;

	public TilePulverizer(BlockPos pos, BlockState state) {
		super(ModBlocks.PULVERIZER_TILE.get(), pos, state, null, 3, 500, 20000, ENERGY_TYPE.CONSUMER, 40);
	}

	private boolean canOutput(ItemStack result) {
		if (result.isEmpty())
			return false;
		final ItemStack output = this.slots.get(OUTPUT_SLOT);
		if (output.isEmpty())
			return true;
		if (!ItemStack.isSameItemSameComponents(output, result))
			return false;
		return output.getCount() + result.getCount() <= Math.min(this.getMaxStackSize(), output.getMaxStackSize());
	}

	@Override
	protected boolean onPrepareProcessStart() {
		// an item left in the process slot (output was full) is finished first
		final ItemStack pending = this.slots.get(PROCESS_SLOT);
		if (!pending.isEmpty()) {
			final PulverizerRecipes.Recipe r = PulverizerRecipes.find(pending);
			if (r == null || !this.canOutput(r.result()))
				return false;
			this.xp = r.experience();
			this.processingTimeTotal = PROCESS_TIME;
			this.processingTime = 0;
			this.dirtyFlag = true;
			return true;
		}
		final ItemStack input = this.slots.get(INPUT_SLOT);
		if (input.isEmpty())
			return false;
		final PulverizerRecipes.Recipe recipe = PulverizerRecipes.find(input);
		if (recipe == null || !this.canOutput(recipe.result()))
			return false;
		this.xp = recipe.experience();
		this.processingTimeTotal = PROCESS_TIME;
		this.processingTime = 0;
		this.slots.set(PROCESS_SLOT, input.split(1));
		this.dirtyFlag = true;
		return true;
	}

	@Override
	protected void onProcessBegin() {
		this.processingFlag = !this.slots.get(PROCESS_SLOT).isEmpty();
	}

	@Override
	protected void onProcessComplete() {
		final PulverizerRecipes.Recipe recipe = PulverizerRecipes.find(this.slots.get(PROCESS_SLOT));
		if (recipe != null && this.canOutput(recipe.result())) {
			final ItemStack output = this.slots.get(OUTPUT_SLOT);
			if (output.isEmpty())
				this.slots.set(OUTPUT_SLOT, recipe.result().copy());
			else
				output.grow(recipe.result().getCount());
			this.slots.set(PROCESS_SLOT, ItemStack.EMPTY);
		}
		// if the output is full the item stays in the process slot and is finished next time
		this.dirtyFlag = true;
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return index == OUTPUT_SLOT;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
		return index == INPUT_SLOT && this.canPlaceItem(index, stack);
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		if (index == INPUT_SLOT)
			return PulverizerRecipes.hasRecipe(stack);
		return false;
	}

	@Override
	public int getContainerSize() {
		return this.slots.size() - 1; // dont show processing slot
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return side == Direction.DOWN ? bottomSlot : sideSlot;
	}

	@Override
	public void dropExtraItems() {
		if (this.level != null && !this.slots.get(PROCESS_SLOT).isEmpty())
			Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.slots.get(PROCESS_SLOT));
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		modules.add(new ModuleProcess(null));
	}
}
