package com.tomevoll.routerreborn.tileentity;

import java.util.ArrayList;
import java.util.Iterator;

import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.container.GuiContainerBase;
import com.tomevoll.routerreborn.gui.block.modules.Module18SlotClient;
import com.tomevoll.routerreborn.gui.block.modules.Module18SlotServer;
import com.tomevoll.routerreborn.gui.block.modules.ModuleRedstoneClient;
import com.tomevoll.routerreborn.tileentity.abstracttiles.TileFarmingMachine;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemGrownBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.FakePlayer;

public class TileHarvester extends TileFarmingMachine {

	public TileHarvester() {
		super(ModBlocks.TILE_HARVESTER, Config.HARVESTER.RFPlant.get(), Config.HARVESTER.RFHarvest.get(), Config.HARVESTER.RFScan.get(), 18, 9, 17);
		setHarvestTickrate(10);
	}

	@Override
	protected void prePlantProcessLocation(BlockPos blockPos, FakePlayer fakePlayer, BlockHitResult raytrace) {
		super.prePlantProcessLocation(blockPos, fakePlayer, raytrace);

		fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, Items.DIAMOND_HOE.getDefaultInstance());
		fakePlayer.getItemInHand(InteractionHand.MAIN_HAND).useOn(new UseOnContext(fakePlayer, InteractionHand.MAIN_HAND, raytrace));
	}

	@Override
	protected boolean overridePlantFunc(BushBlock tree, ItemStack itm, BlockPos p, FakePlayer fakePlayer, int sap_slot) {
		return true;
	}

	Iterator<BlockPos> plst = new ArrayList<BlockPos>().iterator();//

	@Override
	protected boolean runPlant() {
		return false;
	}

	@Override
	protected boolean overrideBreakBlockFunc(BlockState s, BlockPos p, FakePlayer fakePlayer) {

		ItemStack item = s.getBlock().asItem().getDefaultInstance();

		super.breakBlock(s, p);

		if (!(s.getBlock() instanceof StemGrownBlock))
			plantSaplings(p, item);

		return true;
	}

	@Override
	protected boolean plantSaplings(boolean doAction) {
		return false;
	}

	protected boolean plantSaplings(BlockPos p, ItemStack currentPos) {

		for (int v = this.sap_start; v <= this.sap_end; v++) {
			final ItemStack itm = this.inventory.get(v);

			if (!itm.isEmpty() && Block.byItem(itm.getItem()) instanceof IPlantable) {
				final Block block = Block.byItem(itm.getItem());
				if ((block instanceof BushBlock)) {
					final BushBlock tree = (BushBlock) block;

					if (ItemStack.isSame(currentPos, itm) && ItemStack.tagMatches(currentPos, itm)) {

						final BlockHitResult raytrace = new BlockHitResult(new Vec3(0, 0, 0), Direction.UP, p.add(0, -1, 0), true).withDirection(Direction.UP).withPosition(p.add(0, -1, 0));

						this.prePlantProcessLocation(p, fakePlayer, raytrace);
						if ((tree.canSurvive(this.level.getBlockState(p.add(0, 0, 0)), this.level, p)) && (this.level.getBlockState(p).getBlock().isAir(this.level.getBlockState(p), this.level, p))) {
							fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, itm);

							boolean ret = itm.useOn(new UseOnContext(fakePlayer, InteractionHand.MAIN_HAND, raytrace)) == InteractionResult.CONSUME;

							this.inventory.set(v, fakePlayer.getItemInHand(InteractionHand.MAIN_HAND));
							if (ret) {
								// plantList.remove(p);
								this.useEnergy(RF_PLANTING);
								return true;
							}
						}
					}
				}
			}
		} // for
		return false;
	}

	@Override
	protected boolean runScan() {

		if (this.harvestingList.isEmpty() && !plst.hasNext()) {

			plst = BlockPos.betweenClosedStream(getAxisRange()).iterator();
			return true;
		} else {
			for (int i = 0; i < 4; i++)
				if (plst.hasNext()) {
					BlockPos blockPos = plst.next().immutable();
					if (!this.harvestingList.contains(blockPos) && !this.level.isEmptyBlock(blockPos)) {
						BlockState state = world.getBlockState(blockPos);
						if (state.getBlock() instanceof CropBlock) {
							CropBlock crop = (CropBlock) state.getBlock();
							if (crop.isMaxAge(state)) {
								this.harvestingList.pushPose(blockPos);
							}
						} else if (state.getBlock() instanceof StemGrownBlock) {
							this.harvestingList.pushPose(blockPos);
						}
					}
				} else
					break;
		}

		return true;
	}

	@Override
	protected void checkScan() {
		// this.plantSaplings();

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
	public void registerClientModules(GuiContainerBase container, Direction dir) {

		container.registerModule(new Module18SlotClient(new ItemStack(ModBlocks.BLOCK_HARVESTER), true, dir, true));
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

		container.registerModule(new Module18SlotServer(dir));
		super.registerServerModules(container, dir);
	}

}
