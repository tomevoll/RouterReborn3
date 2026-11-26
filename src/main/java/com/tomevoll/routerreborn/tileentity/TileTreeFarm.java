package com.tomevoll.routerreborn.tileentity;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.Module10Slot;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.tileentity.abstracttiles.TileFarmingMachine;
import com.tomevoll.routerreborn.util.TreeScanner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/** Cuts down trees in range (logs + leaves found by {@link TreeScanner}) and replants saplings from slot 9. */
public class TileTreeFarm extends TileFarmingMachine {
	private @Nullable TreeScanner scanner = null;

	public TileTreeFarm(BlockPos pos, BlockState state) {
		super(ModBlocks.TILE_TREE_FARM.get(), pos, state, Config.TREEFARM.RFPlant.get(), Config.TREEFARM.RFHarvest.get(), Config.TREEFARM.RFScan.get(), 10, 9, 9);
	}

	@Override
	protected void checkScan() {
		if (this.scanner != null && !this.scanner.isScanning && !this.scanner.doneList.isEmpty()) {
			for (final BlockPos blockPos : this.scanner.doneList)
				if (!this.harvestingList.contains(blockPos) && !this.level.isEmptyBlock(blockPos))
					this.harvestingList.push(blockPos);

			this.harvestingList.sort(new TreeScanner.CustomComparatorY());
			this.scanner.doneList.clear();
		}
	}

	@Override
	protected ItemStack getHarvestTool() {
		return Items.DIAMOND_AXE.getDefaultInstance();
	}

	@Override
	public int getMaxRange() {
		return Config.TREEFARM.MaxRange.get();
	}

	@Override
	protected boolean runScan() {
		if (this.scanner == null)
			this.scanner = new TreeScanner(this.level, this.worldPosition, this.getAxisRange());
		if (this.scanner.doneList.isEmpty() || this.scanner.isScanning)
			this.scanner.scan();
		return true;
	}

	private void rangeChanged() {
		if (this.level != null && !this.level.isClientSide()) {
			if (this.scanner != null)
				this.scanner.SetRange(this.getAxisRange());
			else
				this.scanner = new TreeScanner(this.level, this.worldPosition, this.getAxisRange());
			this.harvestingList.clear();
		}
	}

	@Override
	public void setOffsetY(int val) {
		super.setOffsetY(val);
		this.rangeChanged();
	}

	@Override
	public void setRange(Direction facing, int range) {
		super.setRange(facing, range);
		this.rangeChanged();
	}

	@Override
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		modules.add(new Module10Slot(new ItemStack(ModBlocks.BLOCK_TREE_FARM.get()), true, side));
		super.registerModules(modules, side, player);
	}
}
