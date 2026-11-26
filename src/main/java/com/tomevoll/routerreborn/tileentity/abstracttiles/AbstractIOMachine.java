package com.tomevoll.routerreborn.tileentity.abstracttiles;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.ISideConfigTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleItemFilter;
import com.tomevoll.routerreborn.gui.block.modules.ModuleSideConfig;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.util.ItemFilter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Single input / single output machine with EnderIO-style side configuration:
 * <ul>
 * <li>each face is None / Input / Output / Both; pipes and hoppers may only insert into the input slot through input
 * faces and only take from the output slot through output faces,</li>
 * <li>auto-input pulls items the machine can process from neighbouring inventories on input faces (filtered by the
 * item filter), auto-output pushes the output into neighbouring inventories on output faces.</li>
 * </ul>
 * Subclasses add their GUI tabs and then {@link #addIOModules(List)}.
 */
public abstract class AbstractIOMachine extends AbstractTileMachine implements ISideConfigTile {
	private static final int[]	NO_SLOTS	= new int[0];
	private static final int	IO_INTERVAL	= 8;

	protected final int[]		sideModes	= { BOTH, BOTH, BOTH, BOTH, BOTH, BOTH };
	protected boolean			autoInput;
	protected boolean			autoOutput;
	/** Restricts what auto-input pulls in. Empty filter = anything the machine can process. */
	protected final ItemFilter	filter		= new ItemFilter(false, false, true);

	public AbstractIOMachine(BlockEntityType<?> type, BlockPos pos, BlockState state, @Nullable RecipeType<? extends AbstractCookingRecipe> recipeType, int slotSize,
			int rfMaxTransfer, int rfStorage, ENERGY_TYPE rfType, int rfTick) {
		super(type, pos, state, recipeType, slotSize, rfMaxTransfer, rfStorage, rfType, rfTick);
	}

	protected int inputSlot() {
		return 0;
	}

	protected int outputSlot() {
		return 1;
	}

	/** Side configuration and item filter tabs. */
	protected void addIOModules(List<GuiModule> modules) {
		modules.add(new ModuleSideConfig(this, null));
		modules.add(new ModuleItemFilter(new ItemStack(ModBlocks.ITEM_ITEMFILTER.get()), Direction.UP, false));
	}

	// ---- side configuration ----------------------------------------------------------------------------------

	@Override
	public int getSideMode(Direction side) {
		return this.sideModes[side.get3DDataValue()];
	}

	@Override
	public void setSideMode(Direction side, int mode) {
		this.sideModes[side.get3DDataValue()] = Math.floorMod(mode, MODES);
		this.setChanged();
	}

	@Override
	public boolean getAutoInput() {
		return this.autoInput;
	}

	@Override
	public void setAutoInput(boolean value) {
		this.autoInput = value;
		this.setChanged();
	}

	@Override
	public boolean getAutoOutput() {
		return this.autoOutput;
	}

	@Override
	public void setAutoOutput(boolean value) {
		this.autoOutput = value;
		this.setChanged();
	}

	@Override
	public BlockState getConfigBlockState() {
		return this.getBlockState();
	}

	// ---- automation access (WorldlyContainer) ----------------------------------------------------------------

	@Override
	public int[] getSlotsForFace(Direction side) {
		final int mode = this.getSideMode(side);
		final boolean in = ISideConfigTile.allowsInput(mode), out = ISideConfigTile.allowsOutput(mode);
		if (in && out)
			return new int[] { this.inputSlot(), this.outputSlot() };
		if (in)
			return new int[] { this.inputSlot() };
		if (out)
			return new int[] { this.outputSlot() };
		return NO_SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
		if (index != this.inputSlot() || !this.canPlaceItem(index, stack))
			return false;
		return direction == null || ISideConfigTile.allowsInput(this.getSideMode(direction));
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return index == this.outputSlot() && ISideConfigTile.allowsOutput(this.getSideMode(direction));
	}

	// ---- auto input / output ---------------------------------------------------------------------------------

	@Override
	protected void tickServer() {
		super.tickServer();
		if (this.level == null || (this.level.getGameTime() + this.worldPosition.asLong()) % IO_INTERVAL != 0)
			return;
		if (this.autoOutput)
			this.pushOutput();
		if (this.autoInput)
			this.pullInput();
	}

	private @Nullable IItemHandler neighbour(Direction d) {
		final BlockEntity be = this.level.getBlockEntity(this.worldPosition.relative(d));
		return be == null ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite()).orElse(null);
	}

	private void pushOutput() {
		for (final Direction d : Direction.values()) {
			final ItemStack out = this.slots.get(this.outputSlot());
			if (out.isEmpty())
				return;
			if (!ISideConfigTile.allowsOutput(this.getSideMode(d)))
				continue;
			final IItemHandler h = this.neighbour(d);
			if (h == null)
				continue;
			final ItemStack rest = ItemHandlerHelper.insertItemStacked(h, out.copy(), false);
			if (rest.getCount() != out.getCount()) {
				this.slots.set(this.outputSlot(), rest);
				this.setChanged();
			}
		}
	}

	private void pullInput() {
		for (final Direction d : Direction.values()) {
			if (!ISideConfigTile.allowsInput(this.getSideMode(d)))
				continue;
			final IItemHandler h = this.neighbour(d);
			if (h == null)
				continue;
			for (int i = 0; i < h.getSlots(); i++) {
				final ItemStack candidate = h.getStackInSlot(i);
				if (candidate.isEmpty() || !this.filterAccepts(candidate) || !this.canPlaceItem(this.inputSlot(), candidate))
					continue;
				final ItemStack input = this.slots.get(this.inputSlot());
				if (!input.isEmpty() && !ItemStack.isSameItemSameComponents(input, candidate))
					continue;
				final int space = Math.min(this.getMaxStackSize(), candidate.getMaxStackSize()) - input.getCount();
				if (space <= 0)
					return;
				final ItemStack got = h.extractItem(i, Math.min(space, 16), false);
				if (got.isEmpty())
					continue;
				if (input.isEmpty())
					this.slots.set(this.inputSlot(), got);
				else
					input.grow(got.getCount());
				this.setChanged();
				return;
			}
		}
	}

	private boolean filterAccepts(ItemStack stack) {
		for (int i = 0; i < this.filter.getSlotCount(); i++)
			if (!this.filter.getSlot(i).isEmpty())
				return this.filter.checkFilter(stack);
		return true; // empty filter: accept everything the machine can process
	}

	// ---- item filter tab (IFakeInventory: index 1..9 = filter slots, values 2/3/4 = meta/oredict/whitelist) --

	@Override
	public int getContainerSize(int side) {
		return this.filter.getSlotCount() + 1;
	}

	@Override
	public ItemStack getItem(int index, int side) {
		return index > 0 && index <= this.filter.getSlotCount() ? this.filter.getSlot(index - 1) : ItemStack.EMPTY;
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
		if (index > 0 && index <= this.filter.getSlotCount()) {
			this.filter.setSlot(index - 1, stack.copy());
			this.setChanged();
		}
	}

	@Override
	public ItemStack removeItemNoUpdate(int index, int side) {
		if (index > 0 && index <= this.filter.getSlotCount()) {
			final ItemStack ret = this.filter.getSlot(index - 1).copy();
			this.filter.setSlot(index - 1, ItemStack.EMPTY);
			this.setChanged();
			return ret;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public int getGuiValueOf(int par, int side) {
		return switch (par) {
		case 2 -> this.filter.getUseMeta() ? 1 : 0;
		case 3 -> this.filter.getUseOreDict() ? 1 : 0;
		case 4 -> this.filter.getWhiteList() ? 1 : 0;
		default -> 0;
		};
	}

	@Override
	public void setValue(int id, int value, int side) {
		switch (id) {
		case 2 -> this.filter.setUseMeta(value == 1);
		case 3 -> this.filter.setUseOreDict(value == 1);
		case 4 -> this.filter.setWhiteList(value == 1);
		default -> {
		}
		}
		this.setChanged();
	}

	@Override
	public void setChanged(int side) {
		this.setChanged();
	}

	// ---- save / load -----------------------------------------------------------------------------------------

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		final int[] modes = in.getIntArray("sideModes").orElse(null);
		for (int i = 0; i < 6; i++)
			this.sideModes[i] = modes != null && modes.length == 6 ? Math.floorMod(modes[i], MODES) : BOTH;
		this.autoInput = in.getBooleanOr("autoInput", false);
		this.autoOutput = in.getBooleanOr("autoOutput", false);
		in.child("ioFilter").ifPresent(this.filter::load);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putIntArray("sideModes", this.sideModes.clone());
		out.putBoolean("autoInput", this.autoInput);
		out.putBoolean("autoOutput", this.autoOutput);
		this.filter.save(out.child("ioFilter"));
	}
}
