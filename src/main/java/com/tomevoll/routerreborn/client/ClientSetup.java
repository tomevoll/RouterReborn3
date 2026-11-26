package com.tomevoll.routerreborn.client;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.gui.craftgrid.beta.ScreenGridBase;
import com.tomevoll.routerreborn.gui.framework.client.ModularScreen;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Client-only registration. Only loaded when running on the client (see {@link com.tomevoll.routerreborn.RouterReborn}). */
public final class ClientSetup {
	private ClientSetup() {
	}

	public static void init(BusGroup modBus) {
		FMLClientSetupEvent.getBus(modBus).addListener(ClientSetup::clientSetup);
		EntityRenderersEvent.RegisterRenderers.BUS.addListener(ClientSetup::registerRenderers);
	}

	private static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			MenuScreens.register(ModBlocks.MODULAR_MENU.get(), ModularScreen::new);
			MenuScreens.register(ModBlocks.CONTAINER_SCROLLING.get(), ScreenGridBase::new);
		});
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		// block entity renderers are registered here (renderer package)
	}
}
