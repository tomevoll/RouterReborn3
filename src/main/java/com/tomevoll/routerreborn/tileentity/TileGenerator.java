package com.tomevoll.routerreborn.tileentity;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.ModuleGenerator;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.ForgeEventFactory;

/** Burns furnace fuel into Forge energy and pushes it into neighbouring energy receivers. */
public class TileGenerator extends AbstractTileMachine {

	private static final int[]				allSlot		= new int[] { 0 };
	private static final int				FUEL_SLOT	= 0;
	private boolean							hasScanned	= false;
	private int								lastSide	= 0;
	private final @Nullable IEnergyStorage[]	sides		= new IEnergyStorage[6];

	public TileGenerator(BlockPos pos, BlockState state) {
		super(ModBlocks.GENERATOR_TILE.get(), pos, state, null, 1, 200, 20000, ENERGY_TYPE.PRODUCER, 40);
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemStackIn, @Nullable Direction direction) {
		return this.isFuel(itemStackIn);
	}

	@Override
	public void dropExtraItems() {
	}

	private boolean isFuel(ItemStack stack) {
		return this.level instanceof ServerLevel ? this.getBurnDuration(stack) > 0 : stack.has(DataComponents.COOKING_FUEL);
	}

	/** Burn time like the vanilla furnace (cooking_fuel component + Forge fuel event); server only. */
	protected int getBurnDuration(ItemStack stackIn) {
		if (stackIn.isEmpty() || !(this.level instanceof ServerLevel sl))
			return 0;
		final LootContext ctx = new LootContext.Builder(new LootParams.Builder(sl)
				.withParameter(LootContextParams.BLOCK_STATE, this.getBlockState())
				.withParameter(LootContextParams.BLOCK_ENTITY, this)
				.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition))
				.withParameter(LootContextParams.CONTAINER, this)
				.create(LootContextParamSets.CONTAINER_PROCESS)).create(Optional.empty());
		final int vanilla = ResolvableInt.getFromItem(stackIn, DataComponents.COOKING_FUEL, CookingFuel::burnTime, ctx, 0);
		return ForgeEventFactory.getItemBurnTime(stackIn, vanilla, null);
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return allSlot;
	}

	@Override
	public boolean hasGuiOnSide(int ordinal) {
		return true;
	}

	@Override
	protected boolean onPrepareProcessStart() {
		final ItemStack	fuel		= this.slots.get(FUEL_SLOT);
		final int		burnTime	= this.getBurnDuration(fuel);
		if (burnTime > 0 && this.rfStorage.getEnergyStored() < this.rfStorage.getMaxEnergyStored()) {
			this.processingTimeTotal = burnTime;
			this.processingTime = 0;
			fuel.shrink(1);
			this.dirtyFlag = true;
			return true;
		}
		return false;
	}

	@Override
	protected void onProcessBegin() {
		this.processingFlag = true;
	}

	@Override
	protected void onProcessComplete() {
		this.processingTimeTotal = 0;
		this.processingTime = 0;
	}

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		modules.add(new ModuleGenerator(null));
	}

	private void scanAround() {
		if (this.level == null)
			return;
		for (final Direction dir : Direction.values()) {
			IEnergyStorage		e	= null;
			final BlockEntity	t	= this.level.getBlockEntity(this.worldPosition.relative(dir));
			if (t != null && !t.isRemoved())
				e = t.getCapability(ForgeCapabilities.ENERGY, dir.getOpposite()).resolve().orElse(null);
			this.sides[dir.ordinal()] = e;
		}
	}

	@Override
	protected void tickServer() {
		super.tickServer();

		if (!this.hasScanned) {
			this.scanAround();
			this.hasScanned = true;
		}

		// push energy round-robin into the neighbours
		final IEnergyStorage cap = this.rfStorage;
		for (int i = 0; i < Direction.values().length; i++) {
			if (this.lastSide >= 6)
				this.lastSide = 0;

			final IEnergyStorage e = this.sides[this.lastSide];
			if (e != null && e.canReceive()) {
				final int	canSend		= cap.extractEnergy(this.rfMaxTransfer, true);
				final int	maxTrans	= e.receiveEnergy(canSend, false);
				cap.extractEnergy(Math.min(canSend, maxTrans), false);
			}
			this.lastSide++;
			if (cap.getEnergyStored() <= 0)
				return;
		}
	}

	@Override
	public void TileNeighborChanged(BlockPos target, @Nullable BlockEntity t) {
		super.TileNeighborChanged(target, t);
		this.scanAround();
	}
}
