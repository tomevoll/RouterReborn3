package com.tomevoll.routerreborn.gui.block.modules;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.block.IFakeInventory;
import com.tomevoll.routerreborn.gui.block.modules.client.ItemFilterView;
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
 * Item filter of one side: 9 filter slots and the filter options, all stored in the tile's {@link IFakeInventory}
 * (values: 0 connector type, 2 use meta, 3 ore dict, 4 blacklist, 5 keep in stock).
 */
public class ModuleItemFilter extends GuiModule {
	public static final int		VAL_CONNECTOR	= 0, VAL_META = 2, VAL_OREDICT = 3, VAL_BLACKLIST = 4, VAL_KEEPSTOCK = 5;

	private final boolean		hasKeepInStock;
	/** Synced fake-inventory values, indexed by the VAL_ constants (unused indices stay null). */
	public final Synced<?>[]	values			= new Synced<?>[6];

	public ModuleItemFilter(@Nullable Direction side) {
		this(new ItemStack(ModBlocks.ITEM_FILTER_CHEST.get()), side, true);
	}

	public ModuleItemFilter(ItemStack icon, @Nullable Direction side, boolean hasKeepStock) {
		super("itemfilter", icon, side);
		this.hasKeepInStock = hasKeepStock;
	}

	public boolean hasKeepInStock() {
		return this.hasKeepInStock;
	}

	public int sideIndex() {
		return this.side == null ? -1 : this.side.ordinal();
	}

	@Override
	protected void setup(ModuleSetup s) {
		final int sideIdx = this.sideIndex();
		final IFakeInventory fake = (IFakeInventory) s.host();
		for (int i = 0; i < 9; i++)
			s.add(new GuiFakeSlotFakeInventory(fake, this.hasKeepInStock ? i : i + 1, 8 + i * 18, 58, sideIdx));
		for (final int id : new int[] { VAL_CONNECTOR, VAL_META, VAL_OREDICT, VAL_BLACKLIST, VAL_KEEPSTOCK })
			this.values[id] = s.syncInt(() -> fake.getGuiValueOf(id, sideIdx), v -> fake.setValue(id, v, sideIdx));
	}

	@SuppressWarnings("unchecked")
	public int get(int id) {
		return ((Synced<Integer>) this.values[id]).get();
	}

	@SuppressWarnings("unchecked")
	public void set(int id, int value) {
		((Synced<Integer>) this.values[id]).set(value);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new ItemFilterView(this);
	}
}
