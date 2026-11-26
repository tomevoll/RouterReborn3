package com.tomevoll.routerreborn.gui.block.modules;

import java.util.LinkedHashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.modules.client.MachineFilterView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.util.InfoTile;
import com.tomevoll.routerreborn.util.TileFilter;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Selects which connected machines (by inventory name) the router visits, white/blacklist and visit-near mode.
 * Lists are synced as ':'-separated strings like before.
 */
public class ModuleMachineFilter extends GuiModule {
	private final ITileFilterTile	tile;
	private final TileFilter		filter;
	private @Nullable String		unfilteredCache;

	/** All machine names that can be filtered (computed once when the GUI opens). */
	public Synced<String>			available;
	/** The selected names. */
	public Synced<String>			selected;
	public Synced<Boolean>			blackList;
	public Synced<Boolean>			visitNear;

	public ModuleMachineFilter(ItemStack icon, ITileFilterTile tile, TileFilter filter, @Nullable Direction side) {
		super("machinefilter", icon, side);
		this.tile = tile;
		this.filter = filter;
	}

	@Override
	protected void setup(ModuleSetup s) {
		s.disableShiftClick();
		this.available = s.syncString(this::unfiltered, null);
		this.selected = s.syncString(() -> String.join(":", this.filter.filterList), v -> {
			this.filter.filterList.clear();
			for (final String name : v.split(":"))
				if (!name.isEmpty())
					this.filter.filterList.add(name);
			this.changed();
		});
		this.blackList = s.syncBool(() -> this.filter.BlackList, v -> {
			this.filter.BlackList = v;
			this.changed();
		});
		this.visitNear = s.syncBool(() -> this.filter.VisitNear, v -> {
			this.filter.VisitNear = v;
			this.changed();
		});
	}

	private String unfiltered() {
		if (this.unfilteredCache == null) {
			final Set<String> names = new LinkedHashSet<>();
			for (final InfoTile ti : this.tile.getUnfilteredList())
				names.add(ti.invName);
			this.unfilteredCache = String.join(":", names);
		}
		return this.unfilteredCache;
	}

	private void changed() {
		this.tile.doRescan();
		if (this.tile instanceof BlockEntity be)
			be.setChanged();
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new MachineFilterView(this);
	}
}
