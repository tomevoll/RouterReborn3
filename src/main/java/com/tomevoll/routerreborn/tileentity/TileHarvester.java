package com.tomevoll.routerreborn.tileentity;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.Module18Slot;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.tileentity.abstracttiles.TileFarmingMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Harvests fully grown crops (and stem-grown fruit like pumpkins/melons) and replants them from slots 9-17. */
public class TileHarvester extends TileFarmingMachine {

	private Iterator<BlockPos> plst = Collections.emptyIterator();

	public TileHarvester(BlockPos pos, BlockState state) {
		super(ModBlocks.TILE_HARVESTER.get(), pos, state, Config.HARVESTER.RFPlant.get(), Config.HARVESTER.RFHarvest.get(), Config.HARVESTER.RFScan.get(), 18, 9, 17);
		this.setHarvestTickrate(10);
	}

	/**
	 * 1.16's StemGrownBlock (pumpkin/melon) is gone: a block counts as stem-grown when an attached stem points at it.
	 */
	private boolean isStemGrown(BlockPos pos) {
		for (final Direction d : Direction.Plane.HORIZONTAL) {
			final BlockState n = this.level.getBlockState(pos.relative(d));
			if (n.getBlock() instanceof AttachedStemBlock && n.getValue(AttachedStemBlock.FACING) == d.getOpposite())
				return true;
		}
		return false;
	}

	@Override
	protected void prePlantProcessLocation(BlockPos blockPos, BlockHitResult raytrace) {
		super.prePlantProcessLocation(blockPos, raytrace);
		// till the soil first
		this.useItemOn(Items.DIAMOND_HOE.getDefaultInstance(), raytrace);
	}

	@Override
	protected boolean overridePlantFunc(VegetationBlock tree, ItemStack itm, BlockPos p, int sap_slot) {
		return true;
	}

	@Override
	protected boolean runPlant() {
		return false;
	}

	@Override
	protected boolean overrideBreakBlockFunc(BlockState s, BlockPos p) {
		final ItemStack	item		= s.getBlock().asItem().getDefaultInstance();
		final boolean	stemGrown	= this.isStemGrown(p);

		super.breakBlock(s, p);

		if (!stemGrown)
			this.plantSaplings(p, item);

		return true;
	}

	@Override
	protected boolean plantSaplings(boolean doAction) {
		return false;
	}

	/** Replant the crop that was just harvested at {@code p}, using the matching seed from the sapling slots. */
	protected boolean plantSaplings(BlockPos p, ItemStack harvested) {
		for (int v = this.sap_start; v <= this.sap_end; v++) {
			final ItemStack itm = this.inventory.get(v);
			if (isPlantable(itm) && Block.byItem(itm.getItem()) instanceof VegetationBlock tree && ItemStack.isSameItemSameComponents(harvested, itm)) {
				final BlockHitResult raytrace = hitTopOfBlockBelow(p);
				this.prePlantProcessLocation(p, raytrace);
				if (tree.defaultBlockState().canSurvive(this.level, p) && this.level.getBlockState(p).isAir() && this.useItemOn(itm, raytrace).consumesAction()) {
					this.useEnergy(this.RF_PLANTING);
					return true;
				}
			}
		}
		return false;
	}

	@Override
	protected boolean runScan() {
		if (this.harvestingList.isEmpty() && !this.plst.hasNext()) {
			this.plst = BlockPos.betweenClosedStream(this.getAxisRange()).map(BlockPos::immutable).iterator();
			return true;
		}
		for (int i = 0; i < 4; i++) {
			if (!this.plst.hasNext())
				break;
			final BlockPos blockPos = this.plst.next();
			if (!this.harvestingList.contains(blockPos) && !this.level.isEmptyBlock(blockPos)) {
				final BlockState state = this.level.getBlockState(blockPos);
				if (state.getBlock() instanceof CropBlock crop) {
					if (crop.isMaxAge(state))
						this.harvestingList.push(blockPos);
				} else if (this.isStemGrown(blockPos))
					this.harvestingList.push(blockPos);
			}
		}
		return true;
	}

	@Override
	protected void checkScan() {
	}

	@Override
	public void setOffsetY(int val) {
		super.setOffsetY(val);
		this.harvestingList.clear();
	}

	@Override
	public void setRange(Direction facing, int range) {
		super.setRange(facing, range);
		this.harvestingList.clear();
	}

	@Override
	public int getMaxRange() {
		return Config.HARVESTER.MaxRange.get();
	}

	@Override
	protected ItemStack getHarvestTool() {
		return Items.DIAMOND_HOE.getDefaultInstance();
	}

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		modules.add(new Module18Slot(new ItemStack(ModBlocks.BLOCK_HARVESTER.get()), true, side, true));
		super.registerModules(modules, side, player);
	}
}
