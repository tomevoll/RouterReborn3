package com.tomevoll.routerreborn.tileentity;

import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.Module10SlotClient;
import com.tomevoll.routerreborn.gui.block.modules.Module10SlotServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneClient;
import com.tomevoll.routerreborn.tileentity.abstracttiles.TileFarmingMachine;
import com.tomevoll.routerreborn.util.TreeScanner;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

public class TileTreeFarm extends TileFarmingMachine {
	TreeScanner SCANNER = null;

	public TileTreeFarm() {
		super(ModBlocks.TILE_TREE_FARM, Config.TREEFARM.RFPlant.get(), Config.TREEFARM.RFHarvest.get(), Config.TREEFARM.RFScan.get(), 10, 9, 9);
	}

	@Override
	protected void checkScan() {
		if (!this.SCANNER.isScanning)
			if (!this.SCANNER.doneList.isEmpty()) {

				for (final BlockPos blockPos : this.SCANNER.doneList)
					if (!this.harvestingList.contains(blockPos) && !this.level.isEmptyBlock(blockPos))
						this.harvestingList.pushPose(blockPos);

				this.harvestingList.sort(this.SCANNER.new CustomComparatorY());
				// this.harvestingList.sort(this.SCANNER.new CustomComparatorXY());
				this.SCANNER.doneList.clear();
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
		if (this.SCANNER == null)
			this.SCANNER = new TreeScanner(this.level, this.worldPosition, this.getAxisRange());
		if (this.SCANNER.doneList.isEmpty() || this.SCANNER.isScanning)
			this.SCANNER.scan();

		return true;
	}

	@Override
	public void setOffsetY(int val) {
		super.setOffsetY(val);
		if (!this.level.isClientSide) {
			if (this.SCANNER != null)
				this.SCANNER.SetRange(this.getAxisRange());
			else
				this.SCANNER = new TreeScanner(this.level, this.worldPosition, this.getAxisRange());
			this.harvestingList.clear();
		}
	}

	@Override
	public void setRange(Direction facing, int range) {
		super.setRange(facing, range);
		if (!this.level.isClientSide) {
			if (this.SCANNER != null)
				this.SCANNER.SetRange(this.getAxisRange());
			else
				this.SCANNER = new TreeScanner(this.level, this.worldPosition, this.getAxisRange());
			this.harvestingList.clear();
		}
	}

	@Override
	public void registerClientModules(GuiContainerBase container, Direction dir) {

		container.registerModule(new Module10SlotClient(new ItemStack(ModBlocks.BLOCK_TREE_FARM), true, dir));
		super.registerClientModules(container, dir);
	}

	@Override
	public void RegisterRedstoneModes(ModuleRedstoneClient handler, Direction side) {
		handler.AddRedstoneMode("Always active", 0);
		handler.AddRedstoneMode("Active High", 1);
		handler.AddRedstoneMode("Active Low", 2);
	}

	@Override
	public void registerServerModules(GuiContainerBase container, Direction dir) {

		container.registerModule(new Module10SlotServer(dir));
		super.registerServerModules(container, dir);
	}

}