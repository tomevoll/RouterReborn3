package com.tomevoll.routerreborn.client;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.RouterReborn;
import com.tomevoll.routerreborn.renderer.BarrelItemRenderer;
import com.tomevoll.routerreborn.blocks.ColorHandler;
import com.tomevoll.routerreborn.gui.block.modules.client.SideConfigBlockRenderer;
import com.tomevoll.routerreborn.gui.craftgrid.beta.ScreenGridBase;
import com.tomevoll.routerreborn.gui.framework.client.ModularScreen;
import com.tomevoll.routerreborn.renderer.CamoBlockStateModel;
import com.tomevoll.routerreborn.renderer.TileAreaRenderer;
import com.tomevoll.routerreborn.renderer.TileBarrelRenderer;
import com.tomevoll.routerreborn.renderer.TileCammoRenderer;
import com.tomevoll.routerreborn.renderer.TileSpecialChestRenderer;
import com.tomevoll.routerreborn.renderer.TileSpecialRouterRenderer;
import com.tomevoll.routerreborn.tileentity.TileEnergyConduit;
import com.tomevoll.routerreborn.tileentity.TileHarvester;
import com.tomevoll.routerreborn.tileentity.TileItemConduit;
import com.tomevoll.routerreborn.tileentity.TileQuarry;
import com.tomevoll.routerreborn.tileentity.TileRouterConduit;
import com.tomevoll.routerreborn.tileentity.TileSpecialChest;
import com.tomevoll.routerreborn.tileentity.TileTreeFarm;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterPictureInPictureRendererEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only registration. Only loaded when running on the client (see {@link com.tomevoll.routerreborn.RouterReborn}).
 * <p>
 * Render layers (old RenderTypeLookup cutout/translucent) are not set any more: 26.x picks the chunk layer per quad from the
 * texture's transparency. Item models are data driven ({@code assets/routerreborn/items/*.json}).
 */
public final class ClientSetup {
	private ClientSetup() {
	}

	public static void init(BusGroup modBus) {
		// barrel item icon shows its contents (needs the access transformer on SpecialModelRenderers.ID_MAPPER)
		SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(RouterReborn.MODID, "barrel_contents"), BarrelItemRenderer.Unbaked.MAP_CODEC);
		FMLClientSetupEvent.getBus(modBus).addListener(ClientSetup::clientSetup);
		EntityRenderersEvent.RegisterRenderers.BUS.addListener(ClientSetup::registerRenderers);
		RegisterColorHandlersEvent.Block.BUS.addListener(ColorHandler::registerBlockColors);
		ModelEvent.ModifyBakingResult.BUS.addListener(CamoBlockStateModel::onModifyBakingResult);
		RenderHighlightEvent.Block.BUS.addListener(HighlightHandler::onHighlightBlock);
		// 3D block in the side configuration tab (fired once, when the GuiRenderer is created)
		RegisterPictureInPictureRendererEvent.BUS.addListener(e -> e.register(new SideConfigBlockRenderer()));
	}

	private static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			MenuScreens.register(ModBlocks.MODULAR_MENU.get(), ModularScreen::new);
			MenuScreens.register(ModBlocks.CONTAINER_SCROLLING.get(), ScreenGridBase::new);
		});
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ModBlocks.CHEST_TILE.get(), TileSpecialChestRenderer<TileSpecialChest>::new);
		event.registerBlockEntityRenderer(ModBlocks.TILE_ROUTER.get(), TileSpecialRouterRenderer::new);
		event.registerBlockEntityRenderer(ModBlocks.TILE_BARREL.get(), TileBarrelRenderer::new);

		event.registerBlockEntityRenderer(ModBlocks.ITEM_CONDUIT_TILE.get(), TileCammoRenderer<TileItemConduit>::new);
		event.registerBlockEntityRenderer(ModBlocks.ENERGY_CONDUIT_TILE.get(), TileCammoRenderer<TileEnergyConduit>::new);
		event.registerBlockEntityRenderer(ModBlocks.ROUTER_CONDUIT_TILE.get(), TileCammoRenderer<TileRouterConduit>::new);

		// range boxes (registered unconditionally now: the Enable* configs aren't loaded yet at this point)
		event.registerBlockEntityRenderer(ModBlocks.QUARRY_TILE.get(), TileAreaRenderer<TileQuarry>::new);
		event.registerBlockEntityRenderer(ModBlocks.TILE_TREE_FARM.get(), TileAreaRenderer<TileTreeFarm>::new);
		event.registerBlockEntityRenderer(ModBlocks.TILE_HARVESTER.get(), TileAreaRenderer<TileHarvester>::new);
	}
}
