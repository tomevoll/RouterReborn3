package com.tomevoll.routerreborn.tileentity.abstracttiles;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.modules.ISideConfigTile;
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
 * item filter of the face it pulls through), auto-output pushes the output into neighbouring inventories on output faces.</li>
 * </ul>
 * Subclasses add their GUI tabs and then {@link #addIOModules(List)}.
 */
public abstract class AbstractIOMachine extends AbstractTileMachine implements ISideConfigTile {
	private static final int[]	NO_SLOTS	= new int[0];
	private static final int	IO_INTERVAL	= 8;

	protected final int[]		sideModes	= { BOTH, BOTH, BOTH, BOTH, BOTH, BOTH };
	/** Per face: pull (input faces) / push (output faces) automatically. */
	protected final boolean[]	sideAuto	= new boolean[6];
	/**
	 * One filter per face (indexed by {@link Direction#get3DDataValue()}): restricts what auto-input pulls in through that
	 * face. Empty filter = anything the machine can process.
	 */
	protected final ItemFilter[]	filters		= new ItemFilter[6];

	public AbstractIOMachine(BlockEntityType<?> type, BlockPos pos, BlockState state, @Nullable RecipeType<? extends AbstractCookingRecipe> recipeType, int slotSize,
			int rfMaxTransfer, int rfStorage, ENERGY_TYPE rfType, int rfTick) {
		super(type, pos, state, recipeType, slotSize, rfMaxTransfer, rfStorage, rfType, rfTick);
		for (int i = 0; i < 6; i++)
			this.filters[i] = new ItemFilter(false, false, true);
	}

	protected int inputSlot() {
		return 0;
	}

	protected int outputSlot() {
		return 1;
	}

	/** Side configuration tab (modes, per-face item filters, auto input/output). */
	protected void addIOModules(List<GuiModule> modules) {
		modules.add(new ModuleSideConfig(this, null));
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
	public boolean getSideAuto(Direction side) {
		return this.sideAuto[side.get3DDataValue()];
	}

	@Override
	public void setSideAuto(Direction side, boolean value) {
		this.sideAuto[side.get3DDataValue()] = value;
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
		// pipes/conduits/hoppers: the face must take input and its filter must accept the item
		return direction == null || ISideConfigTile.allowsInput(this.getSideMode(direction)) && this.filterAccepts(direction, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return index == this.outputSlot() && ISideConfigTile.allowsOutput(this.getSideMode(direction)) && this.filterAccepts(direction, stack);
	}

	// ---- auto input / output ---------------------------------------------------------------------------------

	@Override
	protected void tickServer() {
		super.tickServer();
		if (this.level == null || (this.level.getGameTime() + this.worldPosition.asLong()) % IO_INTERVAL != 0)
			return;
		for (final Direction d : Direction.values()) {
			if (!this.sideAuto[d.get3DDataValue()])
				continue;
			final int mode = this.getSideMode(d);
			if (ISideConfigTile.allowsOutput(mode))
				this.pushOutput(d);
			if (ISideConfigTile.allowsInput(mode))
				this.pullInput(d);
		}
	}

	private @Nullable IItemHandler neighbour(Direction d) {
		final BlockEntity be = this.level.getBlockEntity(this.worldPosition.relative(d));
		return be == null ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite()).orElse(null);
	}

	/** Push the output through face d (if its filter accepts it). */
	private void pushOutput(Direction d) {
		final ItemStack out = this.slots.get(this.outputSlot());
		if (out.isEmpty() || !this.filterAccepts(d, out))
			return;
		final IItemHandler h = this.neighbour(d);
		if (h == null)
			return;
		final ItemStack rest = ItemHandlerHelper.insertItemStacked(h, out.copy(), false);
		if (rest.getCount() != out.getCount()) {
			this.slots.set(this.outputSlot(), rest);
			this.setChanged();
		}
	}

	/** Pull one batch of input through face d (filtered by that face). */
	private void pullInput(Direction d) {
		{
			final IItemHandler h = this.neighbour(d);
			if (h == null)
				return;
			for (int i = 0; i < h.getSlots(); i++) {
				final ItemStack candidate = h.getStackInSlot(i);
				if (candidate.isEmpty() || !this.filterAccepts(d, candidate) || !this.canPlaceItem(this.inputSlot(), candidate))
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

	private boolean filterAccepts(Direction face, ItemStack stack) {
		final ItemFilter filter = this.filters[face.get3DDataValue()];
		for (int i = 0; i < filter.getSlotCount(); i++)
			if (!filter.getSlot(i).isEmpty())
				return filter.checkFilter(stack);
		return true; // empty filter: accept everything the machine can process
	}

	public ItemFilter getFilter(Direction face) {
		return this.filters[face.get3DDataValue()];
	}

	// ---- per-face filters for the side config tab -------------------------------------------------------------
	// IFakeInventory with side = face index (Direction#get3DDataValue): index 1..9 = filter slots,
	// values 2/3/4 = match components ("meta") / tags / whitelist

	private @Nullable ItemFilter filterOf(int side) {
		return side >= 0 && side < 6 ? this.filters[side] : null;
	}

	@Override
	public int getContainerSize(int side) {
		return this.filters[0].getSlotCount() + 1;
	}

	@Override
	public ItemStack getItem(int index, int side) {
		final ItemFilter f = this.filterOf(side);
		return f != null && index > 0 && index <= f.getSlotCount() ? f.getSlot(index - 1) : ItemStack.EMPTY;
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
		final ItemFilter f = this.filterOf(side);
		if (f != null && index > 0 && index <= f.getSlotCount()) {
			f.setSlot(index - 1, stack.copy());
			this.setChanged();
		}
	}

	@Override
	public ItemStack removeItemNoUpdate(int index, int side) {
		final ItemFilter f = this.filterOf(side);
		if (f != null && index > 0 && index <= f.getSlotCount()) {
			final ItemStack ret = f.getSlot(index - 1).copy();
			f.setSlot(index - 1, ItemStack.EMPTY);
			this.setChanged();
			return ret;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public int getGuiValueOf(int par, int side) {
		final ItemFilter f = this.filterOf(side);
		if (f == null)
			return 0;
		return switch (par) {
		case 2 -> f.getUseMeta() ? 1 : 0;
		case 3 -> f.getUseOreDict() ? 1 : 0;
		case 4 -> f.getWhiteList() ? 1 : 0;
		default -> 0;
		};
	}

	@Override
	public void setValue(int id, int value, int side) {
		final ItemFilter f = this.filterOf(side);
		if (f == null)
			return;
		switch (id) {
		case 2 -> f.setUseMeta(value == 1);
		case 3 -> f.setUseOreDict(value == 1);
		case 4 -> f.setWhiteList(value == 1);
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
		final int[] auto = in.getIntArray("sideAuto").orElse(null);
		final boolean oldIn = in.getBooleanOr("autoInput", false), oldOut = in.getBooleanOr("autoOutput", false);
		for (int i = 0; i < 6; i++)
			this.sideAuto[i] = auto != null && auto.length == 6 ? auto[i] != 0
					// worlds from before per-face automation: the old global toggles apply to matching faces
					: ISideConfigTile.allowsInput(this.sideModes[i]) && oldIn || ISideConfigTile.allowsOutput(this.sideModes[i]) && oldOut;
		if (in.child("ioFilter0").isPresent()) {
			for (int i = 0; i < 6; i++) {
				final ItemFilter f = this.filters[i];
				in.child("ioFilter" + i).ifPresent(f::load);
			}
		} else
			// worlds from before per-face filters: the single filter applies to every face
			in.child("ioFilter").ifPresent(old -> {
				for (final ItemFilter f : this.filters)
					f.load(old);
			});
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putIntArray("sideModes", this.sideModes.clone());
		final int[] auto = new int[6];
		for (int i = 0; i < 6; i++)
			auto[i] = this.sideAuto[i] ? 1 : 0;
		out.putIntArray("sideAuto", auto);
		for (int i = 0; i < 6; i++)
			this.filters[i].save(out.child("ioFilter" + i));
	}
}
