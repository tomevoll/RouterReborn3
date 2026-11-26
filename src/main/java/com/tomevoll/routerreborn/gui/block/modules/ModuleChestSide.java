package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.client.ChestSideView;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.iface.IChestUpgrade;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** The 9 upgrade slots of one chest side (container slots 27 + 9 * side index). Only chest upgrades fit. */
public class ModuleChestSide extends GuiModule {
	public ModuleChestSide(@Nullable Direction side) {
		super("chestside", new ItemStack(ModBlocks.SPECIALCHEST_BLOCK.get()), side);
	}

	@Override
	protected void setup(ModuleSetup s) {
		final Container c = MachineSync.container(s);
		final int index = 27 + 9 * (this.side == null ? 0 : this.side.get3DDataValue());
		for (int k = 0; k < 9; ++k)
			s.filteredSlot(c, k + index, 8 + k * 18, 48, stack -> stack.getItem() instanceof IChestUpgrade);
	}

	@Override
	public ModuleView createView() {
		return new ChestSideView(this);
	}
}
