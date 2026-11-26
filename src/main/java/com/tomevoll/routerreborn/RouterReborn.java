package com.tomevoll.routerreborn;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.tomevoll.routerreborn.cablenetwork.WorldGridHandler;
import com.tomevoll.routerreborn.client.ClientSetup;
import com.tomevoll.routerreborn.network.NetworkHandler;
import com.tomevoll.routerreborn.tileentity.TileEntityRouter;
import com.tomevoll.routerreborn.util.PulverizerRecipes;

import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(RouterReborn.MODID)
public final class RouterReborn {
	public static final String	MODID	= "routerreborn";
	public static final Logger	LOGGER	= LogUtils.getLogger();

	public RouterReborn(FMLJavaModLoadingContext context) {
		final var modBus = context.getModBusGroup();

		ModBlocks.register(modBus);
		context.registerConfig(ModConfig.Type.COMMON, Config.spec);
		context.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);

		FMLCommonSetupEvent.getBus(modBus).addListener(this::setup);

		BlockEvent.BreakEvent.BUS.addListener(RouterReborn::blockBreak);
		BlockEvent.EntityPlaceEvent.BUS.addListener(RouterReborn::blockPlace);
		LevelEvent.Unload.BUS.addListener(WorldGridHandler::worldUnload);
		TagsUpdatedEvent.BUS.addListener(e -> PulverizerRecipes.clearCache());

		if (FMLEnvironment.dist == Dist.CLIENT)
			ClientSetup.init(modBus);
	}

	private void setup(final FMLCommonSetupEvent event) {
		event.enqueueWork(NetworkHandler::init);
	}

	/** Routers keep a cached view of nearby inventories; tell them when block entities appear or disappear. */
	private static void blockBreak(BlockEvent.BreakEvent e) {
		if (e.getLevel() instanceof Level level && e.getState().hasBlockEntity() && WorldGridHandler.routers.containsKey(level))
			for (final TileEntityRouter tile : WorldGridHandler.routers.get(level))
				tile.worldBreakBlockEvent(e.getPos());
	}

	private static void blockPlace(BlockEvent.EntityPlaceEvent e) {
		if (e.getLevel() instanceof Level level && e.getPlacedBlock().hasBlockEntity() && WorldGridHandler.routers.containsKey(level))
			for (final TileEntityRouter tile : WorldGridHandler.routers.get(level))
				tile.worldPlaceBlockEvent(e.getPos(), e.getPlacedBlock());
	}
}
