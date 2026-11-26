package com.tomevoll.routerreborn.tileentity;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.AbstractBlockMachine;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.Module18Slot;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRange;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstone;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;
import com.tomevoll.routerreborn.util.EnergyStorageEX;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

/**
 * Mines its range layer by layer downwards into its 18-slot inventory, using Forge energy and a redstone mode.
 * <p>
 * Forge 26.3 has no FakePlayer anymore; the quarry never needed one for more than tool checks, so blocks are now
 * checked against the virtual diamond pickaxe and removed directly.
 */
public class TileQuarry extends AbstractGuiTile implements TickableTile, WorldlyContainer, IGuiRedstoneTile {

	private static final int[]						ALL_SLOTS		= new int[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17 };

	private List<ItemStack>							buffer			= new ArrayList<>();
	protected final EnergyStorageEX					rfStorage		= new EnergyStorageEX(20000, 20000, 0);
	protected final LazyOptional<IEnergyStorage>	energyStorage	= LazyOptional.of(() -> this.rfStorage);
	private final NonNullList<ItemStack>			inventory		= NonNullList.withSize(18, ItemStack.EMPTY);
	private final IItemHandler						internalHandler	= new SidedInvWrapper(this, Direction.DOWN);
	protected final LazyOptional<IItemHandler>		handler			= LazyOptional.of(() -> this.internalHandler);
	boolean											isDone			= false;
	private boolean									isFull;
	int												lastrf			= 0;
	int												lastRunning		= -1;
	boolean											redOK			= false;
	private int										redstoneMode	= 1;
	int												stateCounter	= 0;
	private final ItemStack							tool			= new ItemStack(Items.DIAMOND_PICKAXE);
	private final Stack<BlockPos>					toProcess		= new Stack<>();
	int												yLevel			= 0;

	public TileQuarry(BlockPos pos, BlockState state) {
		super(ModBlocks.QUARRY_TILE.get(), pos, state);
	}

	// ---- mining ----------------------------------------------------------------------------------------------

	private static boolean isSpecialBlock(BlockState state) {
		return state.is(Blocks.COBWEB) || state.is(Blocks.REDSTONE_WIRE) || state.is(Blocks.TRIPWIRE);
	}

	/** Whether the quarry's diamond pickaxe can harvest the block (unbreakable blocks mark the quarry as done). */
	private boolean canHarvest(BlockPos pos) {
		final BlockState state = this.level.getBlockState(pos);
		if ((!state.requiresCorrectToolForDrops() || this.tool.isCorrectToolForDrops(state)) && !isSpecialBlock(state)) {
			if (state.getDestroySpeed(this.level, pos) < 0) {
				this.isDone = true;
				return false;
			}
			return true;
		}
		return false;
	}

	private boolean canUseEnergy(int amount) {
		return this.rfStorage.getEnergyStored() >= amount;
	}

	private boolean checkRedstone() {
		return switch (this.redstoneMode) {
		case 1 -> this.isBlockIndirectlyGettingPowered(this.worldPosition) > 0;
		case 2 -> this.isBlockIndirectlyGettingPowered(this.worldPosition) <= 0;
		default -> true;
		};
	}

	/** Collects the drops of the block plus loose items around it. */
	private List<ItemStack> collectDrops(BlockPos pos) {
		final List<ItemStack> drops = new ArrayList<>();
		final BlockState state = this.level.getBlockState(pos);
		if (this.level.isEmptyBlock(pos))
			return drops;
		this.level.levelEvent(2001, pos, Block.getId(state));

		drops.addAll(Block.getDrops(state, (ServerLevel) this.level, pos, this.level.getBlockEntity(pos), null, this.tool));
		this.useEnergy(Config.QUARRY.UseRFT.get());

		final AABB pickup = new AABB(pos.getX() - 2, pos.getY() - 2, pos.getZ() - 2, pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
		for (final ItemEntity entityItem : this.level.getEntitiesOfClass(ItemEntity.class, pickup))
			if (entityItem.isAlive()) {
				drops.add(entityItem.getItem().copy());
				entityItem.discard();
			}
		return drops;
	}

	/** @return 1 = working, 0 = stopped, 3 = client/idle tick */
	private int harvestNext() {
		if (this.level.isClientSide())
			return 3;

		if (this.level.getGameTime() % 20 == 0) {
			this.redOK = this.checkRedstone();
			this.updateInventory();
		}
		if (this.isFull || !this.redOK || this.isDone)
			return 0;

		if (this.level.getGameTime() % 3 != 0)
			return 3;

		if (!this.canUseEnergy(Config.QUARRY.UseRFT.get())) {
			int ret = 0;
			if (this.lastrf < this.rfStorage.getEnergyStored())
				ret = 1;
			this.lastrf = this.rfStorage.getEnergyStored();
			return ret;
		}

		if (this.toProcess.isEmpty()) {
			final int y = this.worldPosition.getY() + this.offsetY + this.yLevel;
			for (final BlockPos n : BlockPos.betweenClosed(this.worldPosition.getX() - this.W, y, this.worldPosition.getZ() - this.N, this.worldPosition.getX() + this.E, y,
					this.worldPosition.getZ() + this.S))
				if (this.level.containsAnyLiquid(new AABB(n))) {
					if (this.getDestroyFluid())
						this.removeBlock(n);
				} else if (!this.level.isEmptyBlock(n) && !n.equals(this.worldPosition) && this.canHarvest(n))
					this.toProcess.push(n.immutable());

			if (this.toProcess.isEmpty())
				this.yLevel--;
		}
		if (this.toProcess.isEmpty())
			return 1;

		final BlockPos toHarvest = this.toProcess.pop();
		if (!toHarvest.equals(this.worldPosition)) {
			final List<ItemStack> dropped = this.collectDrops(toHarvest);
			this.removeBlock(toHarvest);
			for (final ItemStack itemStack : dropped) {
				final ItemStack ret = ItemHandlerHelper.insertItemStacked(this.internalHandler, itemStack, false);
				if (!ret.isEmpty()) {
					this.isFull = true;
					this.buffer = dropped;
					return 0;
				}
			}
		}
		return 1;
	}

	/** Sets the block to air (like a player breaking it without drops: Block.destroy is still called). */
	private boolean removeBlock(BlockPos pos) {
		final BlockState	state	= this.level.getBlockState(pos);
		final boolean		flag	= this.level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
		if (flag)
			state.getBlock().destroy(this.level, pos, state);
		return flag;
	}

	private void updateInventory() {
		if (!this.isFull)
			return;
		final List<ItemStack> toRemove = new ArrayList<>();
		for (final ItemStack itemStack : this.buffer) {
			final ItemStack ret = ItemHandlerHelper.insertItemStacked(this.internalHandler, itemStack.copy(), false);
			if (ret.isEmpty())
				toRemove.add(itemStack);
		}
		this.buffer.removeAll(toRemove);
		if (this.buffer.isEmpty())
			this.isFull = false;
	}

	private void useEnergy(int amount) {
		this.rfStorage.useEnergyUnchecked(amount);
	}

	public EnergyStorageEX getEnergyStorage() {
		return this.rfStorage;
	}

	@Override
	public void tick() {
		if (this.level == null || this.level.isClientSide())
			return;
		final int res = this.harvestNext();
		if (res != this.lastRunning && res != 3) {
			this.stateCounter++;
			if (this.stateCounter > 10) {
				this.stateCounter = 0;
				this.lastRunning = res;
				final BlockState s = this.level.getBlockState(this.worldPosition);
				if (s.hasProperty(AbstractBlockMachine.RUNNING))
					this.level.setBlock(this.worldPosition, s.setValue(AbstractBlockMachine.RUNNING, res == 1), 3);
			}
		}
	}

	@Override
	public void resetYLevel() {
		this.yLevel = 0;
		this.toProcess.clear();
		this.isDone = false;
		this.setChanged();
	}

	// ---- redstone / GUI --------------------------------------------------------------------------------------

	@Override
	public int getRedstoneMode(Direction side) {
		return this.redstoneMode;
	}

	@Override
	public void setRedstoneMode(int mode, Direction side) {
		this.redstoneMode = mode;
		this.setChanged();
	}

	@Override
	public void RegisterRedstoneModes(ModuleRedstone module, Direction side) {
		module.AddRedstoneMode("Always active", 0);
		module.AddRedstoneMode("Active High", 1);
		module.AddRedstoneMode("Active Low", 2);
	}

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		modules.add(new Module18Slot(new ItemStack(ModBlocks.FURNACE_BLOCK.get()), true, null));
		modules.add(new ModuleRange(this, new ItemStack(Blocks.STONE), null));
		modules.add(new ModuleRedstone(this, null));
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	// ---- capabilities ----------------------------------------------------------------------------------------

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
		if (!this.isRemoved()) {
			if (capability == ForgeCapabilities.ITEM_HANDLER)
				return this.handler.cast();
			if (capability == ForgeCapabilities.ENERGY)
				return this.energyStorage.cast();
		}
		return super.getCapability(capability, facing);
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		this.handler.invalidate();
		this.energyStorage.invalidate();
	}

	// ---- Container / WorldlyContainer ------------------------------------------------------------------------

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return true;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
		return this.inventory.get(index).isEmpty() || ItemStack.isSameItemSameComponents(this.inventory.get(index), stack);
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return ALL_SLOTS;
	}

	@Override
	public void clearContent() {
	}

	@Override
	public int getContainerSize() {
		return 18;
	}

	@Override
	public boolean isEmpty() {
		for (final ItemStack s : this.inventory)
			if (!s.isEmpty())
				return false;
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		if (slot < 0 || slot >= this.inventory.size())
			return ItemStack.EMPTY;
		return this.inventory.get(slot);
	}

	@Override
	public ItemStack removeItem(int index, int count) {
		return ContainerHelper.removeItem(this.inventory, index, count);
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		return ContainerHelper.takeItem(this.inventory, index);
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		this.inventory.set(index, stack);
	}

	// ---- save / load -----------------------------------------------------------------------------------------

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		this.redstoneMode = in.getIntOr("redstoneMode", this.redstoneMode);
		this.isDone = in.getBooleanOr("isDone", this.isDone);
		this.yLevel = in.getIntOr("yLevel", this.yLevel);
		this.rfStorage.readNBT(in);
		for (int i = 0; i < this.inventory.size(); i++)
			this.inventory.set(i, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(in, this.inventory);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putInt("redstoneMode", this.redstoneMode);
		out.putBoolean("isDone", this.isDone);
		out.putInt("yLevel", this.yLevel);
		ContainerHelper.saveAllItems(out, this.inventory, true);
		this.rfStorage.writeNBT(out);
	}
}
