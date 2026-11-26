package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.modules.client.TextView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** A tab that only shows a text (used for installed upgrades, usually removable). */
public class ModuleText extends GuiModule {
	private final String text;

	public ModuleText(ItemStack icon, String text, String id, @Nullable Direction side) {
		super(id, icon, side);
		this.text = text;
	}

	public String getText() {
		return this.text;
	}

	@Override
	protected void setup(ModuleSetup s) {
		s.disableShiftClick();
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new TextView(this);
	}
}
