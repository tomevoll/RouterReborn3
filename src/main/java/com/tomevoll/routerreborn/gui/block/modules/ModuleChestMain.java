package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** The special chest's 27 storage slots. */
public class ModuleChestMain extends GuiModule {
	public ModuleChestMain(@Nullable Direction side) {
		super("chest", new ItemStack(ModBlocks.SPECIALCHEST_BLOCK.get()), side);
	}

	@Override
	protected void setup(ModuleSetup s) {
		final Container c = MachineSync.container(s);
		for (int l = 0; l < 3; ++l)
			for (int k = 0; k < 9; ++k)
				s.slot(c, k + l * 9, 8 + k * 18, 28 + l * 18);
	}
}
