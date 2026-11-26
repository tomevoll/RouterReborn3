package com.tomevoll.routerreborn.tileentity.abstracttiles;

import java.util.Iterator;
import java.util.List;
import java.util.Stack;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRange;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstone;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import com.tomevoll.routerreborn.util.EnergyStorageEX;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

/**
 * Base of the tree farm and harvester: scans its range, harvests (breaks + collects drops), replants from the sapling
 * slots and picks up item entities. Runs on Forge energy and a redstone mode.
 * <p>
 * Forge 26.3 has no FakePlayer/FakePlayerFactory anymore: blocks are broken directly and items are used through a
 * player-less {@link UseOnContext} (see {@link #useItemOn}).
 */
public abstract class TileFarmingMachine extends AbstractGuiTile implements TickableTile, WorldlyContainer, IGuiRedstoneTile {
	protected static final int						DEFAULT_COOLDOWN	= 60;
	int												coolDown			= DEFAULT_COOLDOWN;
	protected final EnergyStorageEX					rfStorage			= new EnergyStorageEX(20000, 20000, 0);
	protected final LazyOptional<IEnergyStorage>	energyStorage		= LazyOptional.of(() -> this.rfStorage);
	public Stack<BlockPos>							harvestingList		= new Stack<>();
	protected final NonNullList<ItemStack>			inventory;
	/** Internal access to the inventory with the same insert rules the capability uses. */
	protected final IItemHandler					internalHandler;
	protected final LazyOptional<IItemHandler>		itemHandler;
	protected ItemStack								overflow			= ItemStack.EMPTY;
	protected @Nullable Iterator<BlockPos>			plantingList;
	protected boolean								redOK				= false;
	protected int									redstoneMode		= 1;
	protected final int								RF_HARVEST;
	protected final int								RF_PLANTING;
	protected final int								RF_SCAN;
	protected final int								sap_end;
	protected final int								sap_start;
	private long									harvestTickRate		= 3;

	public TileFarmingMachine(BlockEntityType<?> type, BlockPos pos, BlockState state, int rfPlanting, int rfHarvest, int rfScan, int invSize, int sapSlotFrom, int sapSlotTo) {
		super(type, pos, state);
		this.RF_PLANTING = rfPlanting;
		this.RF_HARVEST = rfHarvest;
		this.RF_SCAN = rfScan;
		this.inventory = NonNullList.withSize(invSize, ItemStack.EMPTY);
		this.sap_start = sapSlotFrom;
		this.sap_end = sapSlotTo;
		this.internalHandler = new SidedInvWrapper(this, Direction.DOWN);
		this.itemHandler = LazyOptional.of(() -> this.internalHandler);
	}

	protected void setHarvestTickrate(long val) {
		this.harvestTickRate = val;
	}

	// ---- world interaction -----------------------------------------------------------------------------------

	/** Removes the block like a player would (break particles + Block.destroy), without drops. */
	protected void breakBlock(BlockState s, BlockPos p) {
		if (this.level.setBlock(p, Blocks.AIR.defaultBlockState(), 3)) {
			this.level.levelEvent(2001, p, Block.getId(s));
			s.getBlock().destroy(this.level, p, s);
		}
	}

	/** Uses the item on the block clicked in {@code hit}, without a player (the stack is consumed/damaged directly). */
	protected InteractionResult useItemOn(ItemStack stack, BlockHitResult hit) {
		// OFF_HAND: block transformers (hoe) only look at the player's off-hand item when used with the main hand.
		// ItemStack.useOn is skipped on purpose: its Forge place hook requires a player.
		return stack.getItem().useOn(new UseOnContext(this.level, null, InteractionHand.OFF_HAND, stack, hit));
	}

	/** Hit result for clicking the top face of the block below {@code p}. */
	protected static BlockHitResult hitTopOfBlockBelow(BlockPos p) {
		final BlockPos below = p.below();
		return new BlockHitResult(Vec3.atCenterOf(below).add(0, 0.5, 0), Direction.UP, below, false);
	}

	protected static boolean isPlantable(ItemStack stack) {
		return !stack.isEmpty() && Block.byItem(stack.getItem()) instanceof IPlantable;
	}

	protected AABB getAxisRange() {
		return new AABB(Vec3.atLowerCornerOf(this.worldPosition.offset(-this.W, this.offsetY, -this.N)), Vec3.atLowerCornerOf(this.worldPosition.offset(this.E, this.offsetY + 1, this.S)));
	}

	protected List<ItemEntity> getEntityItemsWithin() {
		return this.level.getEntitiesOfClass(ItemEntity.class, this.getAxisRange().inflate(5, 5, 5), Entity::isAlive);
	}

	protected abstract ItemStack getHarvestTool();

	protected boolean insertDrops(ItemStack itemm) {
		ItemStack item = itemm.copy();
		for (int i = this.sap_start; i <= this.sap_end; i++) {
			if (isPlantable(item))
				item = this.internalHandler.insertItem(i, item, false);
			if (item.isEmpty())
				return true;
		}
		item = ItemHandlerHelper.insertItemStacked(this.internalHandler, item, false);
		if (item.isEmpty() || item.getCount() < itemm.getCount())
			return true;

		this.overflow = item;
		return false;
	}

	protected boolean overrideBreakBlockFunc(BlockState s, BlockPos p) {
		return false;
	}

	protected boolean overridePlantFunc(VegetationBlock tree, ItemStack itm, BlockPos p, int sap_slot) {
		return false;
	}

	protected boolean pickupItem(ItemEntity itemEntity) {
		return this.insertDrops(itemEntity.getItem());
	}

	protected boolean plantSaplings(boolean doAction) {
		if (this.plantingList == null || !this.plantingList.hasNext())
			this.plantingList = BlockPos.betweenClosedStream(this.worldPosition.offset(-this.W, this.offsetY, -this.N), this.worldPosition.offset(this.E, this.offsetY, this.S)).map(BlockPos::immutable)
					.iterator();

		this.refillSlots();
		final BlockPos p = this.plantingList.next();

		for (int v = this.sap_start; v <= this.sap_end; v++) {
			final ItemStack itm = this.inventory.get(v);
			if (isPlantable(itm) && Block.byItem(itm.getItem()) instanceof VegetationBlock tree && !this.overridePlantFunc(tree, itm, p, v)) {
				final BlockHitResult raytrace = hitTopOfBlockBelow(p);
				this.prePlantProcessLocation(p, raytrace);
				if (tree.defaultBlockState().canSurvive(this.level, p) && this.level.getBlockState(p).isAir() && doAction && this.useItemOn(itm, raytrace).consumesAction())
					return true;
			}
		}
		return false;
	}

	protected void prePlantProcessLocation(BlockPos blockPos, BlockHitResult raytrace) {
	}

	protected void refillSlots() {
		for (int s = this.sap_start; s <= this.sap_end; s++)
			// refill sapling slot
			if (!this.inventory.get(s).isEmpty() || this.inventory.get(s).getCount() < this.inventory.get(s).getMaxStackSize())
				for (int i = 0; i < this.sap_start; i++)
					if (isPlantable(this.inventory.get(i))) {
						this.inventory.set(i, this.internalHandler.insertItem(s, this.inventory.get(i), false));
						if (this.inventory.get(i).isEmpty())
							break;
					}
	}

	protected boolean runHarvest() {
		if (this.harvestingList != null && !this.harvestingList.isEmpty()) {
			final BlockPos			p		= this.harvestingList.pop();
			final BlockState		s		= this.level.getBlockState(p);
			final List<ItemStack>	drops	= Block.getDrops(s, (ServerLevel) this.level, p, this.level.getBlockEntity(p), null, this.getHarvestTool());

			for (final ItemStack itemStack : drops)
				this.insertDrops(itemStack.copy());
			if (!this.overrideBreakBlockFunc(s, p))
				this.breakBlock(s, p);
			return true;
		}
		return false;
	}

	protected void runPickupItems() {
		this.coolDown--;
		if (this.coolDown <= 0) {
			this.coolDown = DEFAULT_COOLDOWN;
			for (final ItemEntity entityItem : this.getEntityItemsWithin())
				if (this.pickupItem(entityItem))
					entityItem.discard();
		}
	}

	protected boolean runPlant() {
		return this.harvestingList.isEmpty() && this.getEnergyStored() >= this.RF_PLANTING && this.plantSaplings(true);
	}

	protected abstract boolean runScan();

	protected abstract void checkScan();

	// ---- energy / redstone -----------------------------------------------------------------------------------

	public EnergyStorageEX getEnergyStorage() {
		return this.rfStorage;
	}

	public int getEnergyStored() {
		return this.rfStorage.getEnergyStored();
	}

	protected void useEnergy(int value) {
		this.rfStorage.useEnergyUnchecked(value);
	}

	protected boolean checkRedstone() {
		return switch (this.redstoneMode) {
		case 1 -> this.isBlockIndirectlyGettingPowered(this.worldPosition) > 0;
		case 2 -> this.isBlockIndirectlyGettingPowered(this.worldPosition) <= 0;
		default -> true;
		};
	}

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

	// ---- GUI -------------------------------------------------------------------------------------------------

	/** Subclasses add their slot module first, then call super. */
	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		modules.add(new ModuleRange(this, Items.STONE.getDefaultInstance(), side, false, false));
		modules.add(new ModuleRedstone(this, side));
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	@Override
	public int getMaxRange() {
		return 10;
	}

	// ---- capabilities ----------------------------------------------------------------------------------------

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
		if (!this.isRemoved()) {
			if (cap == ForgeCapabilities.ITEM_HANDLER)
				return this.itemHandler.cast();
			if (cap == ForgeCapabilities.ENERGY)
				return this.energyStorage.cast();
		}
		return super.getCapability(cap, side);
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		this.itemHandler.invalidate();
		this.energyStorage.invalidate();
	}

	// ---- Container / WorldlyContainer ------------------------------------------------------------------------

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return !(index >= this.sap_start && index <= this.sap_end);
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
		if (index >= this.sap_start && index <= this.sap_end && !isPlantable(stack))
			return false;
		return this.inventory.get(index).isEmpty() || ItemStack.isSameItemSameComponents(this.inventory.get(index), stack);
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		final int[] ls = new int[this.inventory.size()];
		for (int i = 0; i < this.inventory.size(); i++)
			ls[i] = i;
		return ls;
	}

	@Override
	public void clearContent() {
	}

	@Override
	public int getContainerSize() {
		return this.inventory.size();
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

	// ---- tick ------------------------------------------------------------------------------------------------

	@Override
	public void tick() {
		if (this.level == null || this.level.isClientSide())
			return;

		final long time = this.level.getGameTime();
		if (time % 20 == 0)
			this.redOK = this.checkRedstone();

		if (!this.redOK)
			return;

		if (time % 3 == 0) {
			if (!this.overflow.isEmpty())
				if (this.insertDrops(this.overflow.copy()))
					this.overflow = ItemStack.EMPTY;
				else
					return;
			if (this.getEnergyStored() >= this.RF_SCAN) {
				if (!this.runScan())
					return;
				this.useEnergy(this.RF_SCAN);
			} else
				return;

			this.checkScan();
		}

		if (time % this.harvestTickRate == 0) {
			if (this.getEnergyStored() >= this.RF_HARVEST && this.runHarvest())
				this.useEnergy(this.RF_HARVEST);

			if (this.runPlant())
				this.useEnergy(this.RF_PLANTING);

			this.runPickupItems();
		}
	}

	// ---- save / load -----------------------------------------------------------------------------------------

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		for (int i = 0; i < this.inventory.size(); i++)
			this.inventory.set(i, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(in, this.inventory);
		this.redstoneMode = in.getIntOr("redstoneMode", this.redstoneMode);
		this.rfStorage.readNBT(in);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		ContainerHelper.saveAllItems(out, this.inventory);
		out.putInt("redstoneMode", this.redstoneMode);
		this.rfStorage.writeNBT(out);
	}
}
