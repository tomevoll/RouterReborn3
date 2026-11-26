package com.tomevoll.routerreborn.renderer;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "routerreborn", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class TextureAtlasReg {

	@SuppressWarnings("deprecation")
	@SubscribeEvent
	public static void onStitchEvent(TextureStitchEvent.Pre event) {
		final ResourceLocation stitching = event.getMap().location();
		if (stitching.equals(Sheets.CHEST_SHEET))
			event.registerSprite(TileSpecialChestRenderer.TEXTURE_NORMAL);
		if (event.getMap().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
			event.registerSprite(TileBarrelRenderer.lockIcon);
			event.registerSprite(TileCammoRenderer.BLANK);
			event.registerSprite(TileAreaRenderer.AREA_TINT);

		}
	}

}
