package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.client.MachineView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/** Generator: fuel slot, burn flame and energy bar. */
public class ModuleGenerator extends GuiModule {
	public MachineSync.Values machine;

	public ModuleGenerator(@Nullable Direction side) {
		super("generator", new ItemStack(ModBlocks.GENERATOR_BLOCK.get()), side);
	}

	@Override
	protected void setup(ModuleSetup s) {
		s.slot(MachineSync.container(s), 0, 50, 46);
		this.machine = MachineSync.sync(s);
	}

	@Override
	public ModuleView createView() {
		return new MachineView(this, this.machine, MachineView.Bar.BURN);
	}
}
