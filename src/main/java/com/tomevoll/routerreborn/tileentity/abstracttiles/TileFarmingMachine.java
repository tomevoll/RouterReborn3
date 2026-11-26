package com.tomevoll.routerreborn.tileentity.abstracttiles;

import java.util.Iterator;
import java.util.List;
import java.util.Stack;
import java.util.UUID;

import javax.annotation.Nonnull;

import com.mojang.authlib.GameProfile;
import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRangeClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRangeServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneServer;
import com.tomevoll.routerreborn.util.EnergyStorageEX;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.nbt.CompoundTag;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

public abstract class TileFarmingMachine extends AbstractGuiTile implements TickableTile, WorldlyContainer, IGuiRedstoneTile {
	protected static final int							DEFAULT_COOLDOWN	= 60;
	public static FakePlayer							fakePlayer			= null;
	int													coolDown			= DEFAULT_COOLDOWN;
	protected LazyOptional<? extends IEnergyStorage>	energyStorage;
	public Stack<BlockPos>								harvestingList		= new Stack<>();
	protected NonNullList<ItemStack>					inventory;
	protected LazyOptional<? extends IItemHandler>		itemHandler			= SidedInvWrapper.create(this, Direction.values())[0];
	protected ItemStack									overflow			= ItemStack.EMPTY;
	protected Iterator<BlockPos>						plantingList;
	protected boolean									redOK				= false;
	protected int										redstoneMode		= 1;
	protected final int									RF_HARVEST;																	// = Config.TREEFARM.RFHarvest.get();
	protected final int									RF_PLANTING;
	protected final int									RF_SCAN;																	// = Config.TREEFARM.RFScan.get();
	protected EnergyStorageEX							rfStorage;
	protected int										sap_end;
	protected int										sap_start;
	private long										harvestTickRate		= 3;

	public TileFarmingMachine(BlockEntityType<?> tileEntityTypeIn, int rfPlanting, int rfHarvest, int rfScan, int invSize, int sapSLotFrom, int sapSlotTo) {
		super(tileEntityTypeIn);
		this.RF_PLANTING = rfPlanting;
		this.RF_HARVEST = rfHarvest;
		this.RF_SCAN = rfScan;
		this.inventory = NonNullList.withSize(invSize, ItemStack.EMPTY);
		this.energyStorage = LazyOptional.of(this::createEnergyHandler);
		this.createEnergyHandler();
		this.sap_start = sapSLotFrom;
		this.sap_end = sapSlotTo;
	}

	protected void setHarvestTickrate(long val) {
		this.harvestTickRate = val;
	}

	@SuppressWarnings("deprecation")
	protected void breakBlock(BlockState s, BlockPos p) {

		final boolean flag = s.getBlock().removedByPlayer(s, this.level, p, fakePlayer, true, Blocks.AIR.getFluidState(Blocks.AIR.defaultBlockState()));

		if (flag) {
			this.level.levelEvent(fakePlayer, 2001, p, Block.getId(s));
			s.getBlock().destroy(this.level, p, s);

		}

	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return !(index >= this.sap_start && index <= this.sap_end);
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, Direction direction) {

		if ((index >= this.sap_start && index <= this.sap_end) && !(Block.byItem(stack.getItem()) instanceof IPlantable))
			return false;

		return this.inventory.get(index).isEmpty() || (ItemStack.isSame(this.inventory.get(index), stack) && ItemStack.tagMatches(this.inventory.get(index), stack));
	}

	boolean checkRedstone() {
		switch (this.redstoneMode) {
		case 0:
			return true;
		case 1:
			return this.isBlockIndirectlyGettingPowered(this.getPos()) > 0;
		case 2:
			return this.isBlockIndirectlyGettingPowered(this.getPos()) <= 0;

		default:
			return true;
		}
	}

	protected boolean CheckRedstone() {
		switch (this.redstoneMode) {
		case 0:
			return true;
		case 1:
			return this.isBlockIndirectlyGettingPowered(this.getPos()) > 0;
		case 2:
			return this.isBlockIndirectlyGettingPowered(this.getPos()) <= 0;

		default:
			return true;
		}
	}

	protected abstract void checkScan();

	@Override
	public void clear() {
	}

	@Nonnull
	private IEnergyStorage createEnergyHandler() {
		if (this.rfStorage == null)
			this.rfStorage = new EnergyStorageEX(20000, 20000, 0);

		return this.rfStorage;
	}

	@Override
	public ItemStack decrStackSize(int index, int count) {
		return this.extractItem(index, count, false);
	}

	public ItemStack extractItem(int slot, int amount, boolean simulate) {

		if (simulate)
			return this.inventory.get(slot).copy().split(amount);
		else
			return this.inventory.get(slot).split(amount);

	}

	protected AABB getAxisRange() {
		return new AABB(this.pos.subtract(new Vec3i(this.W, 0, this.N)).add(new Vec3i(0, this.offsetY, 0)), this.pos.add(new Vec3i(this.E, this.offsetY + 1, this.S)));
	}

	@Nonnull
	@Override
	public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, Direction side) {
		if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
			return this.itemHandler.cast();
		else if (cap == CapabilityEnergy.ENERGY)
			return this.energyStorage.cast();

		return LazyOptional.empty();

	}

	// int ENERGY_STORED = 0;
	// final static int ENERGY_CAPACITY = 20000;
	protected EnergyStorageEX getEnergyStorage() {
		return (EnergyStorageEX) this.energyStorage.orElse(null);
	}

	public int getEnergyStored() {
		return this.rfStorage.getEnergyStored();
	}

	protected List<ItemEntity> getEntityItemsWithin() {
		return this.level.getEntitiesOfClass(ItemEntity.class, this.getAxisRange().grow(5, 5, 5), (item) -> item.isAlive());
	}

	@Override
	public int getGuiValueOf(int par, int side) {
		return 0;
	}

	protected abstract ItemStack getHarvestTool();

	@Override
	public int getMaxStackSize(int side) {
		return this.getMaxStackSize();
	}

	@Override
	public int getMaxRange() {
		return 10;
	}

	@Override
	public int getRedstoneMode(Direction side) {
		return this.redstoneMode;
	}

	@Override
	public int getContainerSize() {
		return this.inventory.size();
	}

	@Override
	public int getContainerSize(int side) {
		return this.inventory.size();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {

		final int[] ls = new int[this.inventory.size()];
		for (int i = 0; i < this.inventory.size(); i++)
			ls[i] = i;

		return ls;
	}

	@Override
	public ItemStack getItem(int slot) {
		if (slot >= this.getContainerSize(0))
			return ItemStack.EMPTY;
		return this.inventory.get(slot);
	}

	@Override
	public ItemStack getItem(int index, int side) {
		return this.getItem(index);
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	protected boolean insertDrops(Level world, int x, int y, int z, ItemStack itemm) {
		ItemStack item = itemm.copy();
		for (int i = this.sap_start; i <= this.sap_end; i++) {
			if (Block.byItem(item.getItem()) instanceof IPlantable)
				item = this.itemHandler.resolve().get().insertItem(i, item, false);
			if (item.isEmpty() || item.getCount() <= 0)
				return true;
		}
		item = ItemHandlerHelper.insertItemStacked(this.itemHandler.resolve().get(), item, false);
		if (item.isEmpty() || item.getCount() < itemm.getCount())
			return true;

		this.overflow = item;

		return false;
	}

	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {

		if (this.inventory.get(slot).isEmpty()) {
			this.inventory.set(slot, stack.copy());
			return ItemStack.EMPTY;
		} else if (ItemStack.tagMatches(stack, this.inventory.get(slot)) && ItemStack.isSame(stack, this.inventory.get(slot))) {
			final int	maxInsert	= this.inventory.get(slot).getMaxStackSize() - this.inventory.get(slot).getCount();

			final int	toInsert	= Math.min(maxInsert, stack.getCount());
			this.inventory.get(slot).grow(toInsert);
			final ItemStack ret = stack.copy();
			ret.shrink(toInsert);
			return ret;
		} else
			return stack;
	}

	@Override
	public boolean isEmpty() {
		return false;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void setChanged(int side) {
		this.setChanged();
	}

	protected boolean overrideBreakBlockFunc(BlockState s, BlockPos p, FakePlayer fakePlayer) {
		return false;
	}

	protected boolean overridePlantFunc(BushBlock tree, ItemStack itm, BlockPos p, FakePlayer fakePlayer, int sap_slot) {
		return false;
	}

	protected boolean pickupItem(Level world, ItemEntity itemStack) {
		return this.insertDrops(world, 0, 0, 0, itemStack.getItem());
	}

	protected boolean plantSaplings(boolean doAction) {
		if (this.plantingList == null || !this.plantingList.hasNext())
			this.plantingList = BlockPos.betweenClosedStream(this.pos.add(-this.W, this.offsetY, -this.N), this.pos.add(this.E, this.offsetY, this.S)).iterator();

		this.refillSlots();
		final BlockPos p = this.plantingList.next();

		for (int v = this.sap_start; v <= this.sap_end; v++) {
			final ItemStack itm = this.inventory.get(v);

			if (!itm.isEmpty() && Block.byItem(itm.getItem()) instanceof IPlantable) {
				final Block block = Block.byItem(itm.getItem());
				if ((block instanceof BushBlock)) {

					final BushBlock tree = (BushBlock) block;

					if (!this.overridePlantFunc(tree, itm, p, fakePlayer, v)) {
						final BlockHitResult raytrace = new BlockHitResult(new Vec3(0, 0, 0), Direction.UP, p.add(0, -1, 0), true).withDirection(Direction.UP).withPosition(p.add(0, -1, 0));

						this.prePlantProcessLocation(p, fakePlayer, raytrace);
						if ((tree.canSurvive(this.level.getBlockState(p.add(0, 0, 0)), this.level, p)) && (this.level.getBlockState(p).getBlock().isAir(this.level.getBlockState(p), this.level, p)))
							if (doAction) {

								fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, this.inventory.get(v));

								final boolean ret = itm.useOn(new UseOnContext(fakePlayer, InteractionHand.MAIN_HAND, raytrace)) == InteractionResult.CONSUME;

								this.inventory.set(v, fakePlayer.getItemInHand(InteractionHand.MAIN_HAND));
								if (ret)
									return ret;
							}
					}
				}
			}
		} // for
		return false;
	}

	protected void prePlantProcessLocation(BlockPos blockPos, FakePlayer fakePlayer, BlockHitResult raytrace) {

	}

	@Override
	public void read(BlockState state, CompoundTag nbt) {
		super.read(state, nbt);
		ContainerHelper.loadAllItems(nbt, this.inventory);

		if (nbt.contains("redstoneMode"))
			this.redstoneMode = nbt.getInt("redstoneMode");
		this.getEnergyStorage().readNBT(nbt);
	}

	protected void refillSlots() {
		for (int s = this.sap_start; s <= this.sap_end; s++)
			// refill sapling slot
			if (!this.inventory.get(s).isEmpty() || this.inventory.get(s).getCount() < this.inventory.get(s).getMaxStackSize())
				for (int i = 0; i < this.sap_start; i++)
					if (!this.inventory.get(i).isEmpty())
						if (Block.byItem(this.inventory.get(i).getItem()) instanceof IPlantable) {
							this.inventory.set(i, this.itemHandler.resolve().get().insertItem(s, this.inventory.get(i), false));
							if (this.inventory.get(i).isEmpty())
								break;
						}
	}

	@Override
	public void registerClientModules(GuiContainerBase container, Direction dir) {
		super.registerClientModules(container, dir);

		container.registerModule((new ModuleRangeClient(this, Items.STONE.getDefaultInstance(), dir, false, false)));
		container.registerModule(new ModuleRedstoneClient(this, dir));
	}

	@Override
	public void RegisterRedstoneModes(ModuleRedstoneClient handler, Direction side) {
		handler.AddRedstoneMode("Always active", 0);
		handler.AddRedstoneMode("Active High", 1);
		handler.AddRedstoneMode("Active Low", 2);
	}

	@Override
	public void registerServerModules(GuiContainerBase container, Direction dir) {
		super.registerServerModules(container, dir);

		container.registerModule(new ModuleRangeServer(this, dir));
		container.registerModule(new ModuleRedstoneServer(this, dir));
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {

		return this.extractItem(index, this.inventory.get(index).getCount(), false);
	}

	protected boolean runHarvest() {
		if (!(this.harvestingList == null) && !this.harvestingList.isEmpty()) {

			final BlockPos			p		= this.harvestingList.popPose();
			final BlockState		s		= this.level.getBlockState(p);
			final List<ItemStack>	drops	= s.getDrops(new LootContext.Builder((ServerLevel) this.level).withParameter(LootContextParams.TOOL, this.getHarvestTool()).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(p)));

			for (final ItemStack itemStack : drops)
				this.insertDrops(this.level, this.pos.getX(), this.pos.getY(), this.pos.getZ(), itemStack.copy());
			fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, this.getHarvestTool());
			if (!this.overrideBreakBlockFunc(s, p, fakePlayer))
				this.breakBlock(s, p);
			return true;
		}

		return false;
	}

	protected void runPickupItems() {
		this.coolDown--;
		if (this.coolDown <= 0) {
			this.coolDown = DEFAULT_COOLDOWN;
			final List<ItemEntity> ls = this.getEntityItemsWithin();
			if (ls.size() > 0)
				for (final ItemEntity entityItem : ls)
					if (this.pickupItem(this.level, entityItem))
						entityItem.remove();
		}
	}

	protected boolean runPlant() {

		if (this.harvestingList.isEmpty())
			if (this.getEnergyStored() >= this.RF_PLANTING)
				if (this.plantSaplings(true))
					return true;
		return false;
	}

	protected abstract boolean runScan();

	@Override
	public void setItem(int index, ItemStack stack) {

		this.inventory.set(index, stack);
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
		this.inventory.set(index, stack);
	}

	@Override
	public void setOffsetY(int val) {
		super.setOffsetY(val);

	}

	@Override
	public void setRange(Direction facing, int range) {
		super.setRange(facing, range);

	}

	@Override
	public void setRedstoneMode(int mode, Direction side) {
		this.redstoneMode = mode;
	}

	@Override
	public void setValue(int id, int value, int side) {
	}

	@Override
	public void tick() {
		if (!this.hasLevel() || this.level.isClientSide)
			return;

		if (this.hasLevel()) {
			if (fakePlayer == null)
				fakePlayer = new FakePlayer((ServerLevel) this.level, new GameProfile(UUID.fromString(Config.TREEFARM.FakePlayerUUID.get()), Config.TREEFARM.FakePlayerName.get()));
		} else
			return;

		if (this.level.getLevelData().getGameTime() % 20 == 0)
			this.redOK = this.checkRedstone();

		if (!this.redOK)
			return;

		if (this.level.getLevelData().getGameTime() % 3 == 0) {
			if (!this.overflow.isEmpty())
				if (this.insertDrops(this.level, this.pos.getX(), this.pos.getY(), this.pos.getZ(), this.overflow.copy()))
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

		if (this.level.getLevelData().getGameTime() % harvestTickRate == 0) {
			if (this.getEnergyStored() >= this.RF_HARVEST)
				if (this.runHarvest())
					this.useEnergy(this.RF_HARVEST);

			if (this.runPlant())
				this.useEnergy(this.RF_PLANTING);

			this.runPickupItems();

		}

	}

	protected void useEnergy(int value) {
		this.rfStorage.useEnergyUnchecked(value);
	}

	@Override
	public CompoundTag write(CompoundTag compound) {
		compound = ContainerHelper.saveAllItems(compound, this.inventory);
		compound.putInt("redstoneMode", this.redstoneMode);
		compound = this.getEnergyStorage().fillDefaultJigsawNBT(compound);
		return super.write(compound);
	}

}
