package com.tomevoll.routerreborn.tileentity.abstracttiles;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.iface.IConnector;
import com.tomevoll.routerreborn.iface.IFilter;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public abstract class AbstractConduitConnector implements IFilter, IConnector {
	public boolean			BANDWIDTH_UPGRADE	= false;
	private int				connectionType		= 0;
	protected boolean		forced				= false;
	public int				redstoneMode		= 0;
	public boolean			SPEED_UPGRADE		= false;
	protected BlockEntity	tile;

	public boolean dropUpgrades(BlockEntity conduit) {

		final int	x			= conduit.getBlockPos().getX();
		final int	y			= conduit.getBlockPos().getY();
		final int	z			= conduit.getBlockPos().getZ();
		boolean		isChanged	= false;
		if (this.SPEED_UPGRADE) {
			Containers.dropItemStack(conduit.getLevel(), x, y, z, new ItemStack(ModBlocks.ITEM_SPEED));
			isChanged = true;
			this.SPEED_UPGRADE = false;
		}

		if (this.BANDWIDTH_UPGRADE) {
			Containers.dropItemStack(conduit.getLevel(), x, y, z, new ItemStack(ModBlocks.ITEM_BANDWIDTH));
			isChanged = true;
			this.BANDWIDTH_UPGRADE = false;
		}
		return isChanged;
	}

	@Override
	public int getConnectionType(boolean ignoreForced) {
		return (this.forced == false || ignoreForced) ? this.connectionType : 0;
	}

	@Override
	public boolean getForced() {
		return this.forced;
	}

	@Override
	public int getRedstoneMode() {
		return this.redstoneMode;
	}

	@Override
	public void readFromNBT(CompoundTag tagCompound) {
		this.forced = tagCompound.getBoolean("forced");
		this.connectionType = tagCompound.getInt("connectionType");
		this.redstoneMode = tagCompound.getInt("redstoneMode");
		if (tagCompound.contains("speedupgrade"))
			this.SPEED_UPGRADE = tagCompound.getBoolean("speedupgrade");
		if (tagCompound.contains("bandwidthupgrade"))
			this.BANDWIDTH_UPGRADE = tagCompound.getBoolean("bandwidthupgrade");
	}

	@Override
	public void setConnectionType(TileConduit conduit, int type) {
		this.connectionType = type;
	}

	@Override
	public void setForced(TileConduit conduit, boolean forced) {
		this.forced = forced;
	}

	@Override
	public void setRedstoneMode(int mode) {
		this.redstoneMode = mode;
	}

	@Override
	public void setTile(BlockEntity tile) {
		//this.tile = tile;
	}

	public BlockEntity getTile(BlockPos pos, int i, Level world) {
		if(this.tile == null || this.tile.isRemoved())
		{
			this.tile = world.getBlockEntity(pos.add(Direction.values()[i].getNormal()));
		}
		return this.tile;
		
	}
	
	// @Override
	// public BlockEntity getTile() {
//		return tile;
//	}

	public void uninstallUpgrade(String moduleID, BlockEntity conduit) {
		final int	x	= conduit.getBlockPos().getX();
		final int	y	= conduit.getBlockPos().getY();
		final int	z	= conduit.getBlockPos().getZ();

		if (moduleID.equalsIgnoreCase("speed")) {
			if (this.SPEED_UPGRADE) {
				Containers.dropItemStack(conduit.getLevel(), x, y, z, new ItemStack(ModBlocks.ITEM_SPEED));
				this.SPEED_UPGRADE = false;
				conduit.setChanged();
			}
		} else if (moduleID.equalsIgnoreCase("bandwidth"))
			if (this.BANDWIDTH_UPGRADE) {
				Containers.dropItemStack(conduit.getLevel(), x, y, z, new ItemStack(ModBlocks.ITEM_BANDWIDTH));
				this.BANDWIDTH_UPGRADE = false;
				conduit.setChanged();
			}

	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		tag.putBoolean("forced", this.forced);
		tag.putInt("connectionType", this.connectionType);
		tag.putInt("redstoneMode", this.redstoneMode);
		tag.putBoolean("speedupgrade", this.SPEED_UPGRADE);
		tag.putBoolean("bandwidthupgrade", this.BANDWIDTH_UPGRADE);
		return tag;
	}

}
