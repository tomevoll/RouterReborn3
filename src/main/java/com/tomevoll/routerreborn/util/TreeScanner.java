package com.tomevoll.routerreborn.util;

import java.util.Comparator;
import java.util.Stack;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Finds trees (logs + leaves) in a range, one tree at a time, layer by layer from the bottom. */
public class TreeScanner {

	public static class CustomComparatorY implements Comparator<BlockPos> {
		@Override
		public int compare(BlockPos o1, BlockPos o2) {
			return o1.getY() - o2.getY();
		}
	}

	public Stack<BlockPos>		approvedList	= new Stack<>();
	public Stack<BlockPos>		doneList		= new Stack<>();
	public BlockPos				harvesterPos;
	public boolean				isScanning		= false;
	public @Nullable BlockPos	myPos			= null;
	public AABB					range;
	public Stack<BlockPos>		scanList		= new Stack<>();
	public int					scannerY		= 0;
	private boolean				treeDone		= true;
	public Stack<BlockPos>		treeWaitingList	= new Stack<>();
	private final Level			level;

	public TreeScanner(Level level, BlockPos p, AABB range) {
		this.harvesterPos = p;
		this.range = range;
		this.level = level;
	}

	private void findTrees() {
		final Iterable<BlockPos> blocks = BlockPos.betweenClosed(BlockPos.containing(this.range.minX, this.range.minY, this.range.minZ),
				BlockPos.containing(this.range.maxX, this.range.maxY, this.range.maxZ));

		for (final BlockPos blockPos : blocks)
			if (this.isTree(blockPos))
				if (!this.treeWaitingList.contains(blockPos) && !this.scanList.contains(blockPos) && !this.approvedList.contains(blockPos) && !this.doneList.contains(blockPos))
					this.treeWaitingList.push(blockPos.immutable());
	}

	private boolean matchesValue(BlockPos pos, boolean leaf) {
		if (!leaf)
			return this.range.minX <= pos.getX() && this.range.maxX >= pos.getX() && this.range.minZ <= pos.getZ() && this.range.maxZ >= pos.getZ();
		return this.range.minX - 5 <= pos.getX() && this.range.maxX + 5 >= pos.getX() && this.range.minZ - 5 <= pos.getZ() && this.range.maxZ + 5 >= pos.getZ();
	}

	public boolean isTree(BlockPos pos) {
		final BlockState s = this.level.getBlockState(pos);
		return s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES);
	}

	private boolean pushChangeAndCheckIfDone() {
		if (!this.approvedList.isEmpty()) {
			this.approvedList.sort(new CustomComparatorY());
			this.doneList.addAll(this.approvedList);
			this.approvedList.clear();
			this.scannerY++;
			this.scanList.push(this.myPos.offset(0, this.scannerY, 0));
			return false;
		}
		return true;
	}

	public void scan() {
		if (!this.treeWaitingList.isEmpty() && this.treeDone && this.scanList.isEmpty()) {
			this.myPos = this.treeWaitingList.pop();
			this.treeDone = false;
			this.scanList.push(this.myPos);
			this.scannerY = 0;
			this.isScanning = true;
		}

		if (this.treeWaitingList.isEmpty())
			this.findTrees();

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
		for (final BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1)))
			if (this.isTree(blockPos))
				if (!this.approvedList.contains(blockPos) && this.matchesValue(blockPos, true) && !this.doneList.contains(blockPos) && !this.treeWaitingList.contains(blockPos)) {
					this.scanList.push(blockPos.immutable());
					this.approvedList.push(blockPos.immutable());
				}
	}

	private void scanIt() {
		while (!this.scanList.isEmpty())
			this.scanBlock(this.scanList.pop());
	}

	public void SetRange(AABB newRange) {
		this.range = newRange;
	}
}
