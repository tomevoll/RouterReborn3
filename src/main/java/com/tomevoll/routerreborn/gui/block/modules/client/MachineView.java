package com.tomevoll.routerreborn.gui.block.modules.client;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.modules.MachineSync;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.client.GuiDraw;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Energy bar on the left plus an optional progress arrow or burn flame, shared by the machine/slot tabs. */
public class MachineView extends ModuleView {
	public enum Bar {
		NONE, PROGRESS, BURN
	}

	private final MachineSync.@Nullable Values	values;
	private final Bar							bar;

	public MachineView(GuiModule module, MachineSync.@Nullable Values values, Bar bar) {
		super(module);
		this.values = values;
		this.bar = bar;
	}

	@Override
	public void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		if (this.values == null)
			return;
		GuiDraw.energyBar(g, 10, 28, 10, 50, this.values.capacity().get(), this.values.energy().get());
		final int total = this.values.totalProgress().get();
		final int progress = this.values.progress().get();
		switch (this.bar) {
		case PROGRESS -> GuiDraw.progressBar(g, 75, 47, total, progress, false);
		// the flame shows the remaining burn time
		case BURN -> GuiDraw.burnBar(g, 75, 47, total, progress > 0 ? total - progress : 0, false);
		default -> {
		}
		}
	}
}
