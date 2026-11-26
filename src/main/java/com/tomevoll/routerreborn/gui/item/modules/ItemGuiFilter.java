package com.tomevoll.routerreborn.gui.item.modules;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ItemModuleHost;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.item.modules.client.ItemFilterView;
import com.tomevoll.routerreborn.items.ItemChestUpgradeBase;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Item GUI of the item filter / void upgrade: the 9 list slots and a blacklist checkbox. Settings are read from and
 * written to the held upgrade stack.
 */
public class ItemGuiFilter extends GuiModule {
	protected ItemModuleHost	host;
	public Synced<Boolean>		blacklist;

	public ItemGuiFilter(ItemStack icon) {
		this("filter", icon);
	}

	protected ItemGuiFilter(String id, ItemStack icon) {
		super(id, icon, null);
		this.setTitle(icon.getHoverName());
	}

	protected ItemStack stack() {
		return this.host.getStack();
	}

	/** The held upgrade item, or null if the player switched to something else. */
	protected ItemChestUpgradeBase upgrade() {
		return this.stack().getItem() instanceof ItemChestUpgradeBase u ? u : null;
	}

	@Override
	protected void setup(ModuleSetup s) {
		this.host = (ItemModuleHost) s.host();
		new ItemInventory(this::stack).addSlots(s);
		this.blacklist = s.syncBool(() -> this.upgrade() != null && this.upgrade().isBlackList(this.stack()), v -> {
			if (this.upgrade() != null)
				this.upgrade().setBlackList(v, this.stack());
		});
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new ItemFilterView(this);
	}
}
