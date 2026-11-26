package com.tomevoll.routerreborn.gui.item.modules;

import com.tomevoll.routerreborn.gui.framework.GuiModule;
import com.tomevoll.routerreborn.gui.framework.ItemModuleHost;
import com.tomevoll.routerreborn.gui.framework.ModuleSetup;
import com.tomevoll.routerreborn.gui.framework.Synced;
import com.tomevoll.routerreborn.gui.framework.client.ModuleView;
import com.tomevoll.routerreborn.gui.item.modules.client.ItemAdvancedEjectView;
import com.tomevoll.routerreborn.items.ItemChestUpgradeAdvancedEject;
import com.tomevoll.routerreborn.items.ItemChestUpgradeBase;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Item GUI of the advanced eject/extract upgrades: 9 filter slots and the face of the target inventory
 * (0..5 = Direction index, 6 = default).
 */
public class ItemGuiAdvancedEject extends GuiModule {
	private ItemModuleHost	host;
	public Synced<Integer>	side;

	public ItemGuiAdvancedEject(ItemStack icon) {
		super("eject", icon, null);
		this.setTitle(icon.getHoverName());
	}

	private ItemStack stack() {
		return this.host.getStack();
	}

	@Override
	protected void setup(ModuleSetup s) {
		this.host = (ItemModuleHost) s.host();
		new ItemInventory(this::stack).addSlots(s);
		this.side = s.syncInt(() -> this.stack().getItem() instanceof ItemChestUpgradeAdvancedEject e ? e.getConnectingSide(this.stack()) : ItemChestUpgradeBase.DEFAULT_SIDE,
				v -> {
					if (v >= 0 && v <= ItemChestUpgradeBase.DEFAULT_SIDE && this.stack().getItem() instanceof ItemChestUpgradeAdvancedEject e)
						e.setSide(v, this.stack());
				});
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ModuleView createView() {
		return new ItemAdvancedEjectView(this);
	}
}
