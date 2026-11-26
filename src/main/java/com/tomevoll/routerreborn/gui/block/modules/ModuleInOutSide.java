package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.block.modules.client.InOutSideView;
import com.tomevoll.routerreborn.gui.block.slots.GuiFakeSlotFakeInventory;
import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Router in/out configuration: extract or output, on a side or into a slot index, plus the in/out filter slot (index 0
 * of the tile's {@link IFakeInventory}).
 */
public class ModuleInOutSide extends GuiModule {
	private final IInOutSideTile	tile;
	/** {@link Direction#get3DDataValue()} of the selected side. */
	public Synced<Integer>			inOutSide;
	/** 1 = extract, 0 = output. */
	public Synced<Integer>			inOutMode;
	public Synced<Boolean>			slotMode;
	public Synced<Integer>			slot;

	public ModuleInOutSide(ItemStack icon, IInOutSideTile tile, @Nullable Direction side) {
		super("inoutside", icon, side);
		this.tile = tile;
	}

	@Override
	protected void setup(ModuleSetup s) {
		if (s.host() instanceof IFakeInventory fake)
			s.add(new GuiFakeSlotFakeInventory(fake, 0, 12, 47, -1));
		this.inOutSide = s.syncInt(this.tile::getInOutSide, this.tile::setInOutSide);
		this.inOutMode = s.syncInt(this.tile::getInOutMode, this.tile::setInOutMode);
		this.slotMode = s.syncBool(this.tile::getIsSlotMode, this.tile::setIsSlotMode);
		this.slot = s.syncInt(this.tile::getInOutSlot, v -> this.tile.setInOutSlot(Math.max(0, v)));
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new InOutSideView(this);
	}
}
