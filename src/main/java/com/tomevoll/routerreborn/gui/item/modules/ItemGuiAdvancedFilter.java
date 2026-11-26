package com.tomevoll.routerreborn.gui.item.modules;

import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.item.modules.client.ItemAdvancedFilterView;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Item GUI of the advanced item filter: blacklist plus "use meta" / "use NBT" checkboxes. */
public class ItemGuiAdvancedFilter extends ItemGuiFilter {
	public Synced<Boolean>	useMeta;
	public Synced<Boolean>	useNbt;

	public ItemGuiAdvancedFilter(ItemStack icon) {
		super("filter", icon);
	}

	@Override
	protected void setup(ModuleSetup s) {
		super.setup(s);
		this.useMeta = s.syncBool(() -> this.upgrade() != null && this.upgrade().getUseMeta(this.stack()), v -> {
			if (this.upgrade() != null)
				this.upgrade().setUseMeta(v, this.stack());
		});
		this.useNbt = s.syncBool(() -> this.upgrade() != null && this.upgrade().getUseNBT(this.stack()), v -> {
			if (this.upgrade() != null)
				this.upgrade().setUseNBT(v, this.stack());
		});
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new ItemAdvancedFilterView(this);
	}
}
