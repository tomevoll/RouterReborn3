package com.tomevoll.routerreborn.tileentity.abstracttiles;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRangeSelectTile;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleHost;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/**
 * Base for every block entity with a GUI.
 * <ul>
 * <li>GUI: override {@link #registerModules} to add tabs ({@link GuiModule}s); the same list is built on both sides.</li>
 * <li>Saving: override {@link #loadAdditional}/{@link #saveAdditional} (call super).</li>
 * <li>Client sync: {@link #syncToClients()} sends {@link #writeSync} (defaults to the full save data).</li>
 * </ul>
 * It also stores the work-area range used by the quarry/farms ({@link IGuiRangeSelectTile}).
 */
public abstract class AbstractGuiTile extends BlockEntity implements ModuleHost, IFakeInventory, IGuiRangeSelectTile {

	private boolean				destroyFluid;
	protected int				E		= 10;
	protected int				N		= 10;
	protected int				S		= 10;
	protected int				W		= 10;
	protected int				offsetY	= 0;
	protected boolean			showRange;

	public AbstractGuiTile(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	// ---- GUI -------------------------------------------------------------------------------------------------

	/** Add the GUI tabs for the given side (null = opened without sneaking). Called on server and client. */
	protected void registerModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
	}

	@Override
	public final void addModules(List<GuiModule> modules, @Nullable Direction side, Player player) {
		this.registerModules(modules, side, player);
	}

	@Override
	public boolean stillValid(Player player) {
		return this.level != null && !this.isRemoved() && this.level.getBlockEntity(this.worldPosition) == this
				&& player.distanceToSqr(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) <= 64.0;
	}

	@Override
	public Component getGuiTitle() {
		return this.getBlockState().getBlock().getName();
	}

	/** Whether right-clicking this face opens a GUI. */
	public abstract boolean hasGuiOnSide(int ordinal);

	/** Drop items that are not in the normal inventory (processing slots, upgrades...) when broken. */
	public void dropExtraItems() {
	}

	/** Block is being removed: vanilla drops {@link net.minecraft.world.Container} contents, we add the extras. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		this.dropExtraItems();
	}

	/** A neighbouring block changed (called by {@link com.tomevoll.routerreborn.blocks.AbstractGuiBlock}). */
	public void TileNeighborChanged(BlockPos target, @Nullable BlockEntity t) {
	}

	// ---- sync ------------------------------------------------------------------------------------------------

	/** Data sent to clients on chunk load and {@link #syncToClients()}. Defaults to everything that is saved. */
	protected void writeSync(ValueOutput out) {
		this.saveAdditional(out);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		final TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		this.writeSync(out);
		return out.buildResult();
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	/** Push {@link #writeSync} to every client tracking this block (replaces the old UpdateClients/markBlockForUpdate). */
	public void syncToClients() {
		if (this.level != null && !this.level.isClientSide()) {
			final BlockState s = this.getBlockState();
			this.level.sendBlockUpdated(this.worldPosition, s, s, 3);
		}
	}

	// ---- save / load -----------------------------------------------------------------------------------------

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		this.N = in.getIntOr("rangeN", 10);
		this.S = in.getIntOr("rangeS", 10);
		this.W = in.getIntOr("rangeW", 10);
		this.E = in.getIntOr("rangeE", 10);
		this.offsetY = in.getIntOr("offsetY", 0);
		this.showRange = in.getBooleanOr("showrange", false);
		this.destroyFluid = in.getBooleanOr("destroyFluid", false);
		this.checkRange();
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		this.checkRange();
		out.putInt("rangeN", this.N);
		out.putInt("rangeS", this.S);
		out.putInt("rangeW", this.W);
		out.putInt("rangeE", this.E);
		out.putInt("offsetY", this.offsetY);
		out.putBoolean("showrange", this.showRange);
		out.putBoolean("destroyFluid", this.getDestroyFluid());
	}

	// ---- redstone helpers ------------------------------------------------------------------------------------

	public int getRedstonePower(BlockPos pos, Direction facing) {
		return this.level == null ? 0 : this.level.getSignal(pos, facing);
	}

	/** Highest redstone signal reaching the given position from any side. */
	public int isBlockIndirectlyGettingPowered(BlockPos pos) {
		return this.level == null ? 0 : this.level.getBestNeighborSignal(pos);
	}

	public boolean isBlockPowered(BlockPos pos) {
		return this.level != null && this.level.hasNeighborSignal(pos);
	}

	// ---- range (IGuiRangeSelectTile) -------------------------------------------------------------------------

	protected void checkRange() {
		final int max = this.getMaxRange();
		this.N = Math.max(-max, Math.min(max, this.N));
		this.S = Math.max(-max, Math.min(max, this.S));
		this.W = Math.max(-max, Math.min(max, this.W));
		this.E = Math.max(-max, Math.min(max, this.E));
	}

	@Override
	public boolean getDestroyFluid() {
		return Config.QUARRY.EnforceDestroyFluid.get() || this.destroyFluid;
	}

	@Override
	public void setDestroyFluid(boolean b) {
		this.destroyFluid = Config.QUARRY.EnforceDestroyFluid.get() || b;
		this.setChanged();
	}

	@Override
	public int getMaxRange() {
		return Config.QUARRY.MaxRange.get();
	}

	@Override
	public int getOffsetY() {
		return this.offsetY;
	}

	@Override
	public void setOffsetY(int val) {
		this.offsetY = val;
		this.setChanged();
		this.syncToClients();
	}

	@Override
	public void resetYLevel() {
	}

	@Override
	public int getRange(Direction facing) {
		this.checkRange();
		return switch (facing) {
		case NORTH -> this.N;
		case SOUTH -> this.S;
		case WEST -> this.W;
		case EAST -> this.E;
		case DOWN, UP -> this.offsetY;
		};
	}

	@Override
	public void setRange(Direction facing, int range) {
		switch (facing) {
		case NORTH -> this.N = range;
		case SOUTH -> this.S = range;
		case WEST -> this.W = range;
		case EAST -> this.E = range;
		default -> {
		}
		}
		this.checkRange();
		this.setChanged();
		this.syncToClients();
	}

	@Override
	public boolean getShowRange() {
		return this.showRange;
	}

	@Override
	public void setShowRange(boolean value) {
		this.showRange = value;
		this.setChanged();
		this.syncToClients();
	}

	/** Area rendered by the range overlay. */
	public AABB getRangeBox() {
		return AABB.encapsulatingFullBlocks(this.worldPosition.subtract(new Vec3i(this.W, 0, this.N)),
				this.worldPosition.offset(this.E, this.offsetY + 1, this.S));
	}

	@Override
	public AABB getRenderBoundingBox() {
		return this.getRangeBox();
	}

	// ---- IFakeInventory defaults (per-side "fake" inventories used by some GUIs) ------------------------------

	@Override
	public ItemStack decrStackSize(int index, int count, int side) {
		return ItemStack.EMPTY;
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
		return 0;
	}

	@Override
	public ItemStack getItem(int index, int side) {
		return ItemStack.EMPTY;
	}

	@Override
	public void setChanged(int side) {
	}

	@Override
	public ItemStack removeItemNoUpdate(int index, int side) {
		return ItemStack.EMPTY;
	}

	@Override
	public void setItem(int index, ItemStack stack, int side) {
	}

	@Override
	public void setValue(int id, int value, int side) {
	}
}
