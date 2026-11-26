package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.client.SideConfigView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Per-side input/output configuration of a machine, shown as a rotatable 3D block (see {@link SideConfigView}).
 * Modes per face: {@link ISideConfigTile#NONE}, INPUT, OUTPUT, BOTH; plus auto-input / auto-output toggles.
 */
public class ModuleSideConfig extends GuiModule {
	private final ISideConfigTile		tile;
	/** Mode per face, indexed by {@link Direction#get3DDataValue()}. */
	@SuppressWarnings("unchecked")
	public final Synced<Integer>[]		modes	= new Synced[6];
	public Synced<Boolean>				autoInput;
	public Synced<Boolean>				autoOutput;

	public ModuleSideConfig(ISideConfigTile tile, @Nullable Direction side) {
		super("sideconfig", new ItemStack(ModBlocks.ITEM_WRENCH.get()), side);
		this.tile = tile;
	}

	@Override
	protected void setup(ModuleSetup s) {
		s.hidePlayerInventory();
		for (final Direction d : Direction.values())
			this.modes[d.get3DDataValue()] = s.syncInt(() -> this.tile.getSideMode(d), v -> this.tile.setSideMode(d, Math.floorMod(v, ISideConfigTile.MODES)));
		this.autoInput = s.syncBool(this.tile::getAutoInput, this.tile::setAutoInput);
		this.autoOutput = s.syncBool(this.tile::getAutoOutput, this.tile::setAutoOutput);
	}

	public int getMode(Direction d) {
		return this.modes[d.get3DDataValue()].get();
	}

	/** Client: step the mode of a face forwards (+1) or backwards (-1). */
	public void cycle(Direction d, int step) {
		this.modes[d.get3DDataValue()].set(Math.floorMod(this.getMode(d) + step, ISideConfigTile.MODES));
	}

	public BlockState getBlockState() {
		return this.tile.getConfigBlockState();
	}

	@Override
	public ModuleView createView() {
		return new SideConfigView(this);
	}
}
