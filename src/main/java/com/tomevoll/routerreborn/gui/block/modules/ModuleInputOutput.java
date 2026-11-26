package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.block.modules.client.InputOutputView;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Conduit connector mode: extract (input) or output. Value 0 of the tile's {@link IFakeInventory} for this side. */
public class ModuleInputOutput extends GuiModule {
	/** {@link TileConduit#CONNECTOR_INPUT} or {@link TileConduit#CONNECTOR_OUTPUT}. */
	public Synced<Integer> connectorType;

	public ModuleInputOutput(@Nullable Direction side) {
		super("inout", new ItemStack(ModBlocks.ITEM_CONDUIT_BLOCK.get()), side);
	}

	@Override
	protected void setup(ModuleSetup s) {
		final int sideIdx = this.side == null ? -1 : this.side.ordinal();
		final IFakeInventory fake = (IFakeInventory) s.host();
		this.connectorType = s.syncInt(() -> fake.getGuiValueOf(0, sideIdx), v -> fake.setValue(0, v, sideIdx));
	}

	public boolean isExtract() {
		return this.connectorType.get() == TileConduit.CONNECTOR_INPUT;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new InputOutputView(this);
	}
}
