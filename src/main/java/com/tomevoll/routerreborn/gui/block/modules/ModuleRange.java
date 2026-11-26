package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.modules.client.RangeView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Work area selection: range per horizontal direction, Y offset, show range, destroy fluid, restart. */
public class ModuleRange extends GuiModule {
	public static final int				ACTION_RESTART	= 8;

	private final IGuiRangeSelectTile	tile;
	private final boolean				showDestroyFluid;
	private final boolean				showRestart;

	public Synced<Integer>				maxRange;
	public Synced<Integer>				rangeN, rangeS, rangeW, rangeE;
	public Synced<Integer>				offsetY;
	public Synced<Boolean>				showRange;
	public Synced<Boolean>				destroyFluid;

	public ModuleRange(IGuiRangeSelectTile tile, ItemStack icon, @Nullable Direction side) {
		this(tile, icon, side, true, true);
	}

	public ModuleRange(IGuiRangeSelectTile tile, ItemStack icon, @Nullable Direction side, boolean showDestroyFluid, boolean showRestart) {
		super("rangeselect", icon, side);
		this.tile = tile;
		this.showDestroyFluid = showDestroyFluid;
		this.showRestart = showRestart;
	}

	public IGuiRangeSelectTile getTile() {
		return this.tile;
	}

	public boolean showDestroyFluid() {
		return this.showDestroyFluid;
	}

	public boolean showRestart() {
		return this.showRestart;
	}

	private Synced<Integer> syncRange(ModuleSetup s, Direction d) {
		return s.syncInt(() -> this.tile.getRange(d), v -> this.tile.setRange(d, v));
	}

	@Override
	protected void setup(ModuleSetup s) {
		this.maxRange = s.syncInt(this.tile::getMaxRange);
		this.rangeN = this.syncRange(s, Direction.NORTH);
		this.rangeS = this.syncRange(s, Direction.SOUTH);
		this.rangeW = this.syncRange(s, Direction.WEST);
		this.rangeE = this.syncRange(s, Direction.EAST);
		this.offsetY = s.syncInt(this.tile::getOffsetY, this.tile::setOffsetY);
		this.showRange = s.syncBool(this.tile::getShowRange, this.tile::setShowRange);
		this.destroyFluid = s.syncBool(this.tile::getDestroyFluid, this.tile::setDestroyFluid);
	}

	@Override
	protected void onAction(int action, int value, String text, ServerPlayer player) {
		if (action == ACTION_RESTART)
			this.tile.resetYLevel();
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new RangeView(this);
	}
}
