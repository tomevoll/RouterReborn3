package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.modules.client.MachineView;
import com.tomevoll.routerreborn.gui.block.slots.GuiFurnaceResultSlot;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Processing machine (furnace): input slot 0, output slot 1, progress arrow and energy bar. */
public class ModuleProcess extends GuiModule {
	public MachineSync.Values machine;

	public ModuleProcess(@Nullable Direction side) {
		super("process", new ItemStack(ModBlocks.FURNACE_BLOCK.get()), side);
	}

	@Override
	protected void setup(ModuleSetup s) {
		final Container c = MachineSync.container(s);
		s.slot(c, 0, 50, 46);
		s.add(new GuiFurnaceResultSlot(s.player(), c, 1, 105, 46));
		this.machine = MachineSync.sync(s);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new MachineView(this, this.machine, MachineView.Bar.PROGRESS);
	}
}
