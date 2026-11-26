package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.block.modules.client.SideConfigView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Per-side input/output configuration of a machine, shown as a rotatable 3D block (see {@link SideConfigView}).
 * Modes per face: {@link ISideConfigTile#NONE}, INPUT, OUTPUT, BOTH; plus auto-input / auto-output toggles.
 * <p>
 * One face at a time can be selected (per open menu, not stored on the tile); if that face allows input, its item filter
 * (9 ghost slots + whitelist / match components) is shown. The filters live in the tile's {@link IFakeInventory} with
 * side = face index (values {@link #VAL_META}, {@link #VAL_WHITELIST}).
 */
public class ModuleSideConfig extends GuiModule {
	public static final int				VAL_META		= 2;
	public static final int				VAL_WHITELIST	= 4;
	/** Client → server: set (value = slot 0..8) or clear (value | {@link #GHOST_CLEAR}) a ghost filter slot of the selected face. */
	public static final int				ACTION_GHOST	= 1;
	public static final int				GHOST_CLEAR		= 16;
	/** GUI position of the top-left filter slot (3x3 grid, 18 px apart). */
	public static final int				GRID_X			= 116;
	public static final int				GRID_Y			= 25;

	private final ISideConfigTile		tile;
	/** Server side: the face selected in this menu, or -1. */
	private int							selectedFace	= -1;
	/** Mode per face, indexed by {@link Direction#get3DDataValue()}. */
	@SuppressWarnings("unchecked")
	public final Synced<Integer>[]		modes			= new Synced[6];
	/** Filter options per face (1 / 0); entries stay null if the tile has no fake inventory. */
	@SuppressWarnings("unchecked")
	public final Synced<Integer>[]		whitelist		= new Synced[6];
	@SuppressWarnings("unchecked")
	public final Synced<Integer>[]		matchComponents	= new Synced[6];
	public Synced<Integer>				selected;
	/** Per-face automation (pull on input faces, push on output faces). */
	@SuppressWarnings("unchecked")
	public final Synced<Boolean>[]		auto			= new Synced[6];

	public ModuleSideConfig(ISideConfigTile tile, @Nullable Direction side) {
		super("sideconfig", new ItemStack(ModBlocks.ITEM_WRENCH.get()), side);
		this.tile = tile;
	}

	@Override
	protected void setup(ModuleSetup s) {
		for (final Direction d : Direction.values())
			this.modes[d.get3DDataValue()] = s.syncInt(() -> this.tile.getSideMode(d), v -> this.tile.setSideMode(d, Math.floorMod(v, ISideConfigTile.MODES)));
		for (final Direction d : Direction.values())
			this.auto[d.get3DDataValue()] = s.syncBool(() -> this.tile.getSideAuto(d), v -> this.tile.setSideAuto(d, v));
		// starts at -1 (nothing selected) on the client too, instead of syncInt's default 0 (= Down)
		this.selected = s.sync(ByteBufCodecs.VAR_INT, () -> this.selectedFace, v -> this.selectedFace = v >= 0 && v < 6 ? v : -1, -1, null);
		if (this.tile instanceof final IFakeInventory fake)
			for (int f = 0; f < 6; f++) {
				final int face = f;
				this.whitelist[f] = s.syncInt(() -> fake.getGuiValueOf(VAL_WHITELIST, face), v -> fake.setValue(VAL_WHITELIST, v, face));
				this.matchComponents[f] = s.syncInt(() -> fake.getGuiValueOf(VAL_META, face), v -> fake.setValue(VAL_META, v, face));
				// every face gets its own 3x3 grid at the same place; only the selected (input) face's grid is active
				for (int i = 0; i < 9; i++)
					s.add(new GhostFilterSlot(this, fake, i + 1, GRID_X + (i % 3) * 18, GRID_Y + (i / 3) * 18, face));
			}
	}

	public boolean hasFilters() {
		return this.tile instanceof IFakeInventory;
	}

	public int getMode(Direction d) {
		return this.modes[d.get3DDataValue()].get();
	}

	/** Client: step the mode of a face forwards (+1) or backwards (-1). */
	public void cycle(Direction d, int step) {
		this.setMode(d, this.getMode(d) + step);
	}

	/** Client: set the mode of a face. */
	public void setMode(Direction d, int mode) {
		this.modes[d.get3DDataValue()].set(Math.floorMod(mode, ISideConfigTile.MODES));
	}

	/** Selected face index ({@link Direction#get3DDataValue()}) or -1; works on both sides. */
	public int getSelectedFace() {
		final Integer v = this.selected == null ? null : this.selected.get();
		return v != null && v >= 0 && v < 6 ? v : -1;
	}

	public @Nullable Direction getSelectedDirection() {
		final int f = this.getSelectedFace();
		return f < 0 ? null : Direction.from3DDataValue(f);
	}

	/** Client: select a face (null = none). */
	public void select(@Nullable Direction d) {
		this.selected.set(d == null ? -1 : d.get3DDataValue());
	}

	/** True if the face's filter is in use (the face is selected and is not None). Filters apply to input and output. */
	public boolean isFilterShown(int face) {
		return this.hasFilters() && face >= 0 && face == this.getSelectedFace() && this.getMode(Direction.from3DDataValue(face)) != ISideConfigTile.NONE;
	}

	public boolean getAuto(int face) {
		return face >= 0 && face < 6 && this.auto[face].get();
	}

	/** Client: toggle automation of a face. */
	public void setAuto(int face, boolean value) {
		if (face >= 0 && face < 6)
			this.auto[face].set(value);
	}

	/** Filter option of a face ({@link #whitelist} or {@link #matchComponents}). */
	public boolean getFilterOption(Synced<Integer>[] option, int face) {
		return face >= 0 && face < 6 && option[face] != null && option[face].get() == 1;
	}

	/** Client: set a filter option of a face. */
	public void setFilterOption(Synced<Integer>[] option, int face, boolean value) {
		if (face >= 0 && face < 6 && option[face] != null)
			option[face].set(value ? 1 : 0);
	}

	public BlockState getBlockState() {
		return this.tile.getConfigBlockState();
	}

	/** The block next to the machine on face {@code d} (air if unknown); used for the ghost blocks of the 3D view. */
	public BlockState getNeighbour(Direction d) {
		if (this.tile instanceof final BlockEntity be) {
			final Level level = be.getLevel();
			if (level != null)
				return level.getBlockState(be.getBlockPos().relative(d));
		}
		return Blocks.AIR.defaultBlockState();
	}

	@Override
	protected void onAction(int action, int value, String text, ServerPlayer player) {
		if (action != ACTION_GHOST || !(this.tile instanceof final IFakeInventory fake))
			return;
		final int face = this.selectedFace;
		final int slot = value & 15;
		if (face < 0 || slot > 8 || this.tile.getSideMode(Direction.from3DDataValue(face)) == ISideConfigTile.NONE)
			return;
		// ghost slot: copy one of the carried item, never take it from the player
		final ItemStack carried = this.menu().getCarried();
		fake.setItem(slot + 1, (value & GHOST_CLEAR) != 0 || carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1), face);
	}

	@Override
	public ModuleView createView() {
		return new SideConfigView(this);
	}
}
