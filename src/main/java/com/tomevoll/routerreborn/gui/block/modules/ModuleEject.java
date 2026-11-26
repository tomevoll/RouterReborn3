package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.modules.client.EjectView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Selects the side a machine ejects to (or none). */
public class ModuleEject extends GuiModule {
	private final IEjectTile	tile;
	/** Eject side as {@link Direction#get3DDataValue()}, -1 = disabled. */
	public Synced<Integer>		ejectSide;

	public ModuleEject(ItemStack icon, IEjectTile tile, @Nullable Direction side) {
		super("eject", icon, side);
		this.tile = tile;
	}

	@Override
	protected void setup(ModuleSetup s) {
		this.ejectSide = s.syncInt(() -> {
			final Direction d = this.tile.getEjectVal();
			return d == null ? -1 : d.get3DDataValue();
		}, v -> this.tile.setEjectValue(v < 0 || v > 5 ? null : Direction.from3DDataValue(v)));
	}

	public @Nullable Direction getEjectSide() {
		final int v = this.ejectSide.get();
		return v < 0 || v > 5 ? null : Direction.from3DDataValue(v);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new EjectView(this);
	}
}
