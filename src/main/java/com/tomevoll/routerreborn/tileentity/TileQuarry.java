package com.tomevoll.routerreborn.tileentity;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;
import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.AbstractBlockMachine;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRedstoneTile;
import com.tomevoll.routerreborn.gui.block.modules.Module18SlotClient;
import com.tomevoll.routerreborn.gui.block.modules.Module18SlotServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRangeClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRangeServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneServer;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractGuiTile;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine.ENERGY_TYPE;
import com.tomevoll.routerreborn.util.EnergyStorageEX;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.UUID;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.nbt.CompoundTag;
import com.tomevoll.routerreborn.tileentity.TickableTile;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

public class TileQuarry extends AbstractGuiTile implements TickableTile, WorldlyContainer, IGuiRedstoneTile {

	public static FakePlayer							player;
	private List<ItemStack>								Buffer;
	boolean												couldHarvest	= true;
	protected LazyOptional<? extends IEnergyStorage>	energyStorage;
	protected LazyOptional<? extends IItemHandler>		handler			= SidedInvWrapper.create(this, Direction.values())[0];
	private final NonNullList<ItemStack>				inventory		= NonNullList.withSize(18, ItemStack.EMPTY);
	boolean												isDone			= false;
	private boolean										isFull;
	int													lastrf			= 0;
	int													lastRunning		= -1;
	boolean												redOK			= false;
	private int											redstoneMode	= 1;
	int													retry			= 0;
	protected EnergyStorageEX							rfStorage;
	protected ENERGY_TYPE								rfType;
	int													stateCounter	= 0;
	ItemStack											tool			= new ItemStack(Items.DIAMOND_PICKAXE);
	Stack<BlockPos>										toProcess		= new Stack<BlockPos>();
	UUID												uuid			= UUID.randomUUID();
	int													yLevel			= 0;

	public TileQuarry() {
		super(ModBlocks.QUARRY_TILE);
		if (this.hasLevel() && !this.level.isClientSide)
			player = new FakePlayer((ServerLevel) this.level, new GameProfile(this.uuid, "[rr_fakePlayer]"));
		this.energyStorage = LazyOptional.of(this::createEnergyHandler);
		this.createEnergyHandler();
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return true;
	}

	private boolean isCorrectToolForDrops(Player player, Level world, BlockPos pos) {

		final BlockState state = world.getBlockState(pos);
		player.setItemInHand(InteractionHand.MAIN_HAND, this.tool.copy());
		player.resetAttackStrengthTicker();
		/* player#canHarvestBlock */
		if (player.hasCorrectToolForDrops(state))
			if (state.isCorrectToolForDrops(world, pos, player))
				if (!this.isSpecialBlock(state.getBlock())) {
					final float str = state.getDestroySpeed(world, pos);
					if (str < 0) {
						this.isDone = true;
						return false;
					}
					return true;
				}
		return false;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, Direction direction) {
		if (this.inventory.get(index).isEmpty())
			return true;

		return ItemStack.isSame(this.inventory.get(index), stack) && ItemStack.tagMatches(this.inventory.get(index), stack);
	}

	private boolean canUseEnergy(Integer integer) {
		return this.rfStorage.getEnergyStored() >= integer;
	}

	boolean checkRedstone() {
		switch (this.redstoneMode) {
		case 0:
			return true;
		case 1:
			return this.isBlockIndirectlyGettingPowered(this.getBlockPos()) > 0;
		case 2:
			return this.isBlockIndirectlyGettingPowered(this.getBlockPos()) <= 0;

		default:
			return true;
		}
	}

	@Override
	public void clear() {
	}

	private IEnergyStorage createEnergyHandler() {
		if (this.rfStorage == null)
			this.rfStorage = new EnergyStorageEX(20000, 20000, 0);

		return this.rfStorage;
	}

	@Override
	public ItemStack decrStackSize(int index, int count) {
		return this.extractItem(index, count, false);
	}

	@Override
	public void dropExtraItems() {
	}

	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (simulate)
			return this.inventory.get(slot).copy().split(amount);
		else
			return this.inventory.get(slot).split(amount);

	}

	@Override
	public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> capability, @Nullable Direction facing) {

		if (!this.removed && capability == net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
			return this.handler.cast();

		if (!this.removed && capability == net.minecraftforge.energy.CapabilityEnergy.ENERGY)
			return this.energyStorage.cast();

		return super.getCapability(capability, facing);
	}

	protected EnergyStorageEX getEnergyStorage() {
		return (EnergyStorageEX) this.energyStorage.orElse(null);
	}

	@Override
	public int getMaxStackSize(int side) {
		return this.getMaxStackSize();
	}

	@Override
	public double getViewDistance() {
		return 128;
	}

	@Override
	public int getRedstoneMode(Direction side) {
		return this.redstoneMode;
	}

	@Override
	public int getContainerSize() {
		return 18;
	}

	@Override
	public int getContainerSize(int side) {
		return 18;
	}

	public int getSlotLimit(int slot) {
		return this.inventory.get(slot).getMaxStackSize();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return new int[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17 };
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

	private List<ItemStack> playerDestroy(Player player, Level world, BlockPos pos) {
		final List<ItemStack>	drops	= new ArrayList<ItemStack>();

		final BlockState		state	= world.getBlockState(pos);

		if (world.isEmptyBlock(pos))
			return drops;
		world.levelEvent(player, 2001, pos, Block.getId(state));

		final List<ItemStack> lst = state.getDrops(new LootContext.Builder((ServerLevel) world).withParameter(LootContextParams.TOOL, this.tool).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)));
		this.useEnergy(Config.QUARRY.UseRFT.get());

		drops.addAll(lst);

		final AABB		pickup		= new AABB(pos.add(-2, -2, -2), pos.add(2, 2, 2));
		final List<ItemEntity>	entities	= world.getEntitiesOfClass(ItemEntity.class, pickup);

		for (final ItemEntity entityItem : entities)
			if (entityItem.isAlive()) {
				drops.add(entityItem.getItem().copy());
				entityItem.remove();

			}

		return drops;
	}

	private int harvestNext() {

		if (!this.level.isClientSide) {
			if (this.level.getLevelData().getGameTime() % 20 == 0) {
				this.redOK = this.checkRedstone();
				// showRange = !redOK;
				// UpdateClients();
				this.updateInventory();
			}
			if (this.isFull)
				return 0;

			if (!this.redOK)
				return 0;

			if (this.isDone)
				return 0;

			if (player == null) // 47c35b8e-cbcb-458c-ad49-6ee6f209623c
				player = new FakePlayer((ServerLevel) this.level, new GameProfile(UUID.fromString(Config.QUARRY.FakePlayerUUID.get()), Config.QUARRY.FakePlayerName.get()));

			if (this.level.getLevelData().getGameTime() % 3 == 0) {

				if (!this.canUseEnergy(Config.QUARRY.UseRFT.get())) {
					int ret = 0;
					if (this.lastrf < this.rfStorage.getEnergyStored())
						ret = 1;
					this.lastrf = this.rfStorage.getEnergyStored();

					return ret;
				}

				if (this.toProcess.isEmpty()) {

					BlockPos.betweenClosed(this.getBlockPos().getX() - this.W, this.getBlockPos().getY() + this.offsetY + this.yLevel, this.getBlockPos().getZ() - this.N, this.getBlockPos().getX() + this.E, this.getBlockPos().getY() + this.offsetY
							+ this.yLevel, this.getBlockPos().getZ() + this.S).forEach(n -> {

								if (this.level.containsAnyLiquid(new AABB(n))) {
									if (this.getDestroyFluid())
										this.removeBlock(n, true);
								} else if (!this.level.isEmptyBlock(n) && !n.equals(this.worldPosition) && this.isCorrectToolForDrops(player, this.level, n))
									this.toProcess.pushPose(n.toImmutable());

							});
					if (this.toProcess.isEmpty()) {
						this.yLevel--;
						this.retry = 0;
					}

				}
				if (this.toProcess.isEmpty())
					return 1;
				final BlockPos toHarvest = this.toProcess.popPose();

				if (!toHarvest.equals(this.getBlockPos())) {
					final List<ItemStack> dropped = this.playerDestroy(player, this.level, toHarvest);
					this.removeBlock(toHarvest, true);
					for (final ItemStack itemStack : dropped) {
						final ItemStack ret = ItemHandlerHelper.insertItemStacked(this.handler.resolve().get(), itemStack, false);
						if (!ret.isEmpty()) {
							this.isFull = true;
							this.Buffer = dropped;
							return 0;
						}
					}
				}
				return 1;
			}
		}
		return 3;
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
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

	public boolean mayPlace(int slot, ItemStack stack) {
		return this.inventory.get(slot).isEmpty() || ItemStack.isSame(stack, this.inventory.get(slot)) && ItemStack.tagMatches(stack, this.inventory.get(slot));
	}

	boolean isSpecialBlock(Block block) {
		return block == Blocks.COBWEB || block == Blocks.REDSTONE_WIRE || block == Blocks.TRIPWIRE;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void read(BlockState state, CompoundTag nbt) {
		super.read(state, nbt);
		if (nbt.contains("redstoneMode"))
			this.redstoneMode = nbt.getInt("redstoneMode");
		if (nbt.contains("isDone"))
			this.isDone = nbt.getBoolean("isDone");
		if (nbt.contains("yLevel"))
			this.yLevel = nbt.getInt("yLevel");

		this.getEnergyStorage().readNBT(nbt);
		ContainerHelper.loadAllItems(nbt, this.inventory);
	}

	@Override
	public void registerClientModules(GuiContainerBase container, Direction dir) {
		super.registerClientModules(container, dir);
		container.registerModule(new Module18SlotClient(new ItemStack(ModBlocks.FURNACE_BLOCK), true, null));
		container.registerModule(new ModuleRangeClient(this, new ItemStack(Blocks.STONE), null));
		container.registerModule(new ModuleRedstoneClient(this, null));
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
		container.registerModule(new Module18SlotServer(null));
		container.registerModule(new ModuleRangeServer(this, null));
		container.registerModule(new ModuleRedstoneServer(this, null));
	}

	@SuppressWarnings("deprecation")
	private boolean removeBlock(BlockPos pos, boolean canHarvest) {
		final BlockState	iblockstate	= this.level.getBlockState(pos);
		final boolean		flag		= iblockstate.getBlock().removedByPlayer(iblockstate, this.level, pos, player, canHarvest, Blocks.AIR.getFluidState(Blocks.AIR.defaultBlockState()));

		if (flag)
			iblockstate.getBlock().destroy(this.level, pos, iblockstate);

		return flag;
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {

		return this.extractItem(index, this.inventory.get(index).getCount(), false);
	}

	@Override
	public void resetYLevel() {
		this.yLevel = 0;
		this.toProcess.clear();
		this.isDone = false;
		this.setChanged();
	}

	@Override
	public void setItem(int index, ItemStack stack) {

		this.inventory.set(index, stack);
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
		this.inventory.set(index, stack);
	}

	@Override
	public void setRedstoneMode(int mode, Direction side) {
		this.redstoneMode = mode;
	}

	@Override
	public void tick() {
		if (!this.level.isClientSide) {

			final int res = this.harvestNext();
			if (res != this.lastRunning && res != 3) {
				this.stateCounter++;

				if (this.stateCounter > 10) {
					this.stateCounter = 0;
					this.lastRunning = res;
					if (res == 1)
						this.level.setBlock(this.worldPosition, this.level.getBlockState(this.worldPosition).setValue(AbstractBlockMachine.RUNNING, true), 3);
					else if (res == 0)
						this.level.setBlock(this.worldPosition, this.level.getBlockState(this.worldPosition).setValue(AbstractBlockMachine.RUNNING, false), 3);
				}

			}
		}
	}

	private void updateInventory() {

		if (this.isFull) {
			final List<ItemStack> toRemove = new ArrayList<ItemStack>();

			for (final ItemStack itemStack : this.Buffer) {
				final ItemStack ret = ItemHandlerHelper.insertItemStacked(this.handler.resolve().get(), itemStack.copy(), false);
				if (!ret.isEmpty())
					this.isFull = true;
				else
					toRemove.add(itemStack);
			}

			if (!toRemove.isEmpty())
				for (final ItemStack itemStack : toRemove)
					this.Buffer.remove(itemStack);

			if (this.Buffer.isEmpty())
				this.isFull = false;
		}

	}

	private void useEnergy(int rfTick2) {
		this.rfStorage.useEnergyUnchecked(rfTick2);
	}

	@Override
	public CompoundTag write(CompoundTag compound) {
		compound.putInt("redstoneMode", this.redstoneMode);
		compound.putBoolean("isDone", this.isDone);
		compound.putInt("yLevel", this.yLevel);

		ContainerHelper.saveAllItems(compound, this.inventory, true);
		compound = this.getEnergyStorage().fillDefaultJigsawNBT(compound);
		return super.write(compound);
	}
}
