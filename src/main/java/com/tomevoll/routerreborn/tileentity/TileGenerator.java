package com.tomevoll.routerreborn.tileentity;

import javax.annotation.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.ModuleGeneratorClient;
import com.tomevoll.routerreborn.gui.block.modules.ModuleGeneratorServer;
import com.tomevoll.routerreborn.tileentity.abstracttiles.AbstractTileMachine;

import java.util.Stack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

public class TileGenerator extends AbstractTileMachine {

	private static final int[]	allSlot		= new int[] { 0 };
	private final int			FUEL_SLOT	= 0;
	boolean						hasScanned	= false;
	Stack<IEnergyStorage>		lst			= new Stack<IEnergyStorage>();
	IEnergyStorage[]			sides		= new IEnergyStorage[6];

	public TileGenerator() {
		super(ModBlocks.GENERATOR_TILE, null, 1, 200, 20000, ENERGY_TYPE.PRODUCER, 40);
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemStackIn, @Nullable Direction direction) {
		return AbstractFurnaceBlockEntity.isFuel(itemStackIn);
	}

	@Override
	public ItemStack decrStackSize(int index, int count, int side) {
		return null;
	}

	@Override
	public void dropExtraItems() {
	}

	protected int getBurnDuration(ItemStack stackIn) {
		return ForgeHooks.getBurnDuration(stackIn);// net.minecraftforge.event.ForgeEventFactory.getItemBurnTime(stackIn, ret == -1 ? 0 : ret);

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
	public int getContainerSize(int side) {
		return 1;
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return allSlot;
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
	public void setChanged(int side) {
	}

	@Override
	protected boolean onPrepareProcessStart() {

		final ItemStack fuel = this.slots.get(this.FUEL_SLOT);
		if (AbstractFurnaceBlockEntity.isFuel(fuel) && this.getEnergyStorage().getEnergyStored() < this.getEnergyStorage().getMaxEnergyStored()) {
			this.processingTimeTotal = this.getBurnDuration(fuel);
			this.processingTime = 0;
			this.slots.get(this.FUEL_SLOT).shrink(1);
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
	public void read(BlockState state, CompoundTag compound) {
		super.read(state, compound);
		this.scanAround();
	}

	@Override
	public void registerClientModules(GuiContainerBase container, Direction dir) {
		container.registerModule(new ModuleGeneratorClient(null));
	}

	@Override
	public void registerServerModules(GuiContainerBase container, Direction dir) {
		container.registerModule(new ModuleGeneratorServer(null));
	}

	@Override
	public ItemStack removeItemNoUpdate(int index, int side) {
		return null;
	}

	private void scanAround() {
		if (this.hasLevel())
			for (final Direction dir : Direction.values()) {
				final BlockEntity t = this.level.getBlockEntity(this.worldPosition.add(dir.getNormal()));
				if (t != null && !t.isRemoved()) {
					final IEnergyStorage e = t.getCapability(CapabilityEnergy.ENERGY, dir.getOpposite()).orElse(null);
					if (e != null)
						this.sides[dir.getIndex()] = e;
				}
			}

	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
	}

	@Override
	public void setValue(int id, int value, int side) {
	}

	int lastSide = 0;
	@Override
	protected void tickServer() {
		super.tickServer();

		if (!this.hasScanned) {
			this.scanAround();
			this.hasScanned = true;
		}

		
		
		
		final IEnergyStorage cap = this.getEnergyStorage();
		this.lst.clear();
		
		
		for(int i = 0; i < Direction.values().length; i++)
		{
			if(lastSide >= 6)
				lastSide = 0;
			
			final IEnergyStorage e = this.sides[lastSide];
			if (e != null)
				if (e.canReceive())
				{ 
					int canSend = cap.extractEnergy(this.rfMaxTransfer, true);
					int				maxTrans	=  e.receiveEnergy(canSend, false);
					cap.extractEnergy(Math.min(canSend, maxTrans), false);
					
				}
			lastSide++;
			if(cap.getEnergyStored() <=0)
				return;
		}
		
		/*
		for (final Direction dir : Direction.values()) {
			// BlockEntity t = world.getBlockEntity(pos.add(dir.getNormal()));
			// if (t != null && !t.isRemoved()) {
			final IEnergyStorage e = this.sides[dir.getIndex()];// t.getCapability(CapabilityEnergy.ENERGY, dir.getOpposite()).orElse(null);
			if (e != null)
				if (e.canReceive() && e.receiveEnergy(this.rfMaxTransfer, true) > 0)
					this.lst.pushPose(e);

		}

		final int count = this.lst.size();
		if (this.lst.size() > 0)
			for (int i = 0; i < this.lst.size(); i++) {
				final IEnergyStorage	stor		= this.lst.popPose();
				final int				maxTrans	= cap.extractEnergy(this.rfMaxTransfer/count, true);
				int						canSend		= stor.receiveEnergy(maxTrans, true);
				canSend = cap.extractEnergy(Math.min(canSend, maxTrans), false);
				stor.receiveEnergy(canSend, false);
			}
*/
	}

	@Override
	public void TileNeighborChanged(BlockPos target, BlockEntity t) {
		super.TileNeighborChanged(target, t);
		this.scanAround();
	}

}
