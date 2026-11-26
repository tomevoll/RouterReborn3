package com.tomevoll.routerreborn.gui.block.modules;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.modules.client.RedstoneView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Redstone mode selection tab. The tile lists its modes in {@link IGuiRedstoneTile#RegisterRedstoneModes}. */
public class ModuleRedstone extends GuiModule {
	public record RedstoneMode(String displayName, int id) {
	}

	private final IGuiRedstoneTile		tile;
	private final List<RedstoneMode>	modes	= new ArrayList<>();
	public Synced<Integer>				mode;

	public ModuleRedstone(IGuiRedstoneTile tile, @Nullable Direction side) {
		super("redstone", new ItemStack(Items.REDSTONE), side);
		this.tile = tile;
	}

	public void AddRedstoneMode(String displayName, int id) {
		this.modes.add(new RedstoneMode(displayName, id));
	}

	public List<RedstoneMode> getModes() {
		return this.modes;
	}

	@Override
	protected void setup(ModuleSetup s) {
		s.disableShiftClick();
		this.modes.clear();
		this.tile.RegisterRedstoneModes(this, this.side);
		this.mode = s.syncInt(() -> this.tile.getRedstoneMode(this.side), v -> this.tile.setRedstoneMode(v, this.side));
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new RedstoneView(this);
	}
}
