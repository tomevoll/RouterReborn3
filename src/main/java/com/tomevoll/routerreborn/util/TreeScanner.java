package com.tomevoll.routerreborn.util;

import java.util.Collections;
import java.util.Comparator;
import java.util.Stack;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;

public class TreeScanner {

	public class CustomComparatorY implements Comparator<BlockPos> {
		@Override
		public int compare(BlockPos o1, BlockPos o2) {
			return o1.getY() - o2.getY();
		}

	}
	
	public class CustomComparatorXY implements Comparator<BlockPos> {
		@Override
		public int compare(BlockPos o1, BlockPos o2) {
			if(o1.getY() < o2.getY())
				return 1;
			
			
			
			return  (o1.getX() + o2.getX()) - (o1.getZ() + o2.getZ());
		}

	}
	public class CustomComparatorZ implements Comparator<BlockPos> {
		@Override
		public int compare(BlockPos o1, BlockPos o2) {
			return (o1.getX() < o2.getX() ? 1 : 0) - (o1.getZ() < o2.getZ() ? 1 : 0) - (o1.getY() < o2.getY() ? 1 : 0);
		}

	}

	public Stack<BlockPos>	approvedList	= new Stack<BlockPos>();
	public Stack<BlockPos>	doneList		= new Stack<BlockPos>();
	Vec3i				DOWN			= new Vec3i(0, -1, 0);
	Vec3i				EAST			= new Vec3i(1, 0, 0);
	public BlockPos			harvesterPos	= null;
	public boolean			isScanning		= false;
	public BlockPos			myPos			= null;
	Vec3i				NE				= new Vec3i(1, 0, -1);
	Vec3i				NORTH			= new Vec3i(0, 0, -1);
	Vec3i				NW				= new Vec3i(-1, 0, -1);
	public AABB	range;
	public Stack<BlockPos>	scanList		= new Stack<BlockPos>();
	public int				scannerY		= 0;
	Vec3i				SE				= new Vec3i(1, 0, 1);
	Vec3i				SOUTH			= new Vec3i(0, 0, 1);
	Vec3i				SW				= new Vec3i(-1, 0, 1);
	private boolean			treeDone		= true;
	public Stack<BlockPos>	treeWaitingList	= new Stack<BlockPos>();
	Vec3i				UP				= new Vec3i(0, 1, 0);

	Vec3i				WEST			= new Vec3i(-1, 0, 0);

	Level					world			= null;

	/**
	 *
	 */
	public TreeScanner(Level w, BlockPos p, AABB axisAlignedBB) {
		this.harvesterPos = p;
		this.range = axisAlignedBB;
		this.level = w;
	}

	private void findTrees() {

		final Iterable<BlockPos> blocks = BlockPos.betweenClosed(new BlockPos(this.range.minX, this.range.minY, this.range.minZ), new BlockPos(this.range.maxX, this.range.maxY, this.range.maxZ)); // pos.add(-1, -1, -1), pos.add(1, 1,
																																																			// 1));
		// BlockPos.betweenClosedStream(harvesterPos.add(-range, 2, -range), harvesterPos.add(range, 2, range));

		for (final BlockPos blockPos : blocks)
			if (this.isTree(blockPos))
				if (!this.treeWaitingList.contains(blockPos) && !this.scanList.contains(blockPos) && !this.approvedList.contains(blockPos) && !this.doneList.contains(blockPos))
					this.treeWaitingList.pushPose(blockPos.toImmutable());
	}

	private boolean matchesValue(BlockPos pos, boolean leaf) {
		if (!leaf)
			return this.range.minX <= pos.getX() && this.range.maxX >= pos.getX() && this.range.minZ <= pos.getZ() && this.range.maxZ >= pos.getZ();
		// return (((harvesterPos.getX() - range) <= pos.getX()) && ((harvesterPos.getX() + range) >= pos.getX()) && ((harvesterPos.getZ() - range) <= pos.getZ()) && ((harvesterPos.getZ() + range) >= pos.getZ()));

		return this.range.minX - 5 <= pos.getX() && this.range.maxX + 5 >= pos.getX() && this.range.minZ - 5 <= pos.getZ() && this.range.maxZ + 5 >= pos.getZ();
		// (((harvesterPos.getX() - (range + 5)) <= pos.getX()) && ((harvesterPos.getX() + (range + 5)) >= pos.getX()) && ((harvesterPos.getZ() - (range + 5)) <= pos.getZ()) && ((harvesterPos.getZ() + (range + 5)) >= pos.getZ()));

	}

	public boolean isTree(BlockPos pos) {
		final Block b = this.level.getBlockState(pos).getBlock();

		return (b.is(BlockTags.LOGS) || b.is(BlockTags.LEAVES));
	}

	private boolean pushChangeAndCheckIfDone() {
		if (!this.approvedList.isEmpty()) {
			// sort it

			Collections.sort(this.approvedList, new CustomComparatorY());
			// Collections.sort(approvedList, new CustomComparatorZ());

			this.doneList.addAll(this.approvedList);
			this.approvedList.clear();
			this.scannerY++;
			this.scanList.pushPose(this.myPos.add(0, this.scannerY, 0));
			return false;
		} else
			return true;
	}

	public void scan() {

		if (!(this.treeWaitingList == null) && !this.treeWaitingList.isEmpty() && this.treeDone == true && this.scanList.isEmpty()) {
			this.myPos = this.treeWaitingList.popPose();
			this.treeDone = false;
			this.scanList.pushPose(this.myPos);
			this.scannerY = 0;
			this.isScanning = true;
		}

		if (this.treeWaitingList == null || this.treeWaitingList.isEmpty())
			this.findTrees();
		// doneList.clear();

		if (this.myPos == null)
			return;

		this.scanIt();
		this.treeDone = this.pushChangeAndCheckIfDone();

		if (this.treeDone)
			this.myPos = null;

		if (this.treeDone && this.treeWaitingList.isEmpty())
			this.isScanning = false;

	}

	private void scanBlock(BlockPos pos) {
		// Iterable<BlockPos> blocks = BlockPos.betweenClosedStream(new BlockPos(range.minX, range.minY, range.minZ), new BlockPos(range.maxX, range.maxY, range.maxZ)); // pos.add(-1, -1, -1), pos.add(1, 1, 1));

		final Iterable<BlockPos> blocks = BlockPos.betweenClosed(pos.add(-1, -1, -1), pos.add(1, 1, 1));
		for (final BlockPos blockPos : blocks)
			if (this.isTree(blockPos))
				if (!this.approvedList.contains(blockPos) && this.matchesValue(blockPos, true) && !this.doneList.contains(blockPos) && !this.treeWaitingList.contains(blockPos)) {
					this.scanList.pushPose(blockPos.toImmutable());
					this.approvedList.pushPose(blockPos.toImmutable());
				}

	}

	private void scanIt() {
		while (!this.scanList.isEmpty()) {
			final BlockPos p = this.scanList.popPose();
			this.scanBlock(p);
		}
	}

	public void SetRange(AABB newRange) {
		this.range = newRange;
		// approvedList.clear();
		// treeWaitingList.clear();

	}

}
