package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.modules.client.MachineView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** 3x3 grid (container slots 0-8) plus one extra slot (9), optional energy bar. */
public class Module10Slot extends GuiModule {
	private final boolean				showPower;
	public MachineSync.@Nullable Values	machine;

	public Module10Slot(ItemStack icon, boolean showPower, @Nullable Direction side) {
		super("10slot", icon, side);
		this.showPower = showPower;
	}

	@Override
	protected void setup(ModuleSetup s) {
		final Container c = MachineSync.container(s);
		for (int l = 0; l < 3; ++l)
			for (int k = 0; k < 3; ++k)
				s.slot(c, k + l * 3, 8 + 18 * 3 + k * 18, 28 + l * 18);
		s.slot(c, 9, 26, 28);
		if (this.showPower)
			this.machine = MachineSync.sync(s);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new MachineView(this, this.machine, MachineView.Bar.NONE);
	}
}
