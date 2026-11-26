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

/**
 * 18 container slots (0-17) as a 6x3 grid, or split into two 3x3 grids (slots 0-8 right, 9-17 left), optional energy
 * bar.
 */
public class Module18Slot extends GuiModule {
	private final boolean				showPower;
	private final boolean				split;
	public MachineSync.@Nullable Values	machine;

	public Module18Slot(ItemStack icon, boolean showPower, @Nullable Direction side) {
		this(icon, showPower, side, false);
	}

	public Module18Slot(ItemStack icon, boolean showPower, @Nullable Direction side, boolean splitSlots) {
		super("18slot", icon, side);
		this.showPower = showPower;
		this.split = splitSlots;
	}

	@Override
	protected void setup(ModuleSetup s) {
		final Container c = MachineSync.container(s);
		if (!this.split) {
			for (int l = 0; l < 3; ++l)
				for (int k = 0; k < 6; ++k)
					s.slot(c, k + l * 6, 8 + 18 * 3 + k * 18, 28 + l * 18);
		} else {
			for (int l = 0; l < 3; ++l)
				for (int k = 0; k < 3; ++k)
					s.slot(c, k + l * 3, 8 + 18 * 2 + (k + 4) * 18, 28 + l * 18);
			for (int l = 0; l < 3; ++l)
				for (int k = 0; k < 3; ++k)
					s.slot(c, k + (l + 3) * 3, 8 + 18 * 2 + k * 18, 28 + l * 18);
		}
		if (this.showPower)
			this.machine = MachineSync.sync(s);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new MachineView(this, this.machine, MachineView.Bar.NONE);
	}
}
