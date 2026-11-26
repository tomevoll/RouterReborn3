package com.tomevoll.routerreborn.renderer.registry;

import com.tomevoll.routerreborn.renderer.ModelbakeClass;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class RenderRegistryClient {

	private static final List<MyModelRenderer> registered = new ArrayList<MyModelRenderer>();

	private static boolean contains(String res) {
		return registered.stream().filter(t -> t.res.equalsIgnoreCase(res)).findAny().isPresent();
	}

	@SubscribeEvent
	public static void onModelBakeEvent(ModelBakeEvent event) {

		// Replace the mapping with our ISmartBlockModel, using the existing mapped model as the base for the smart model.

		for (final MyModelRenderer modelRenderer : registered)
			event.getModelRegistry().forEach((res, baked) -> {
				final String	starter		= res.getPath();
				final String	namespace	= res.getNamespace();

				if ((namespace + ":" + starter).equalsIgnoreCase(modelRenderer.res)) {
					final ModelbakeClass customModel = new ModelbakeClass(baked, (ModelResourceLocation) res);
					event.getModelRegistry().replace(res, customModel);
				}
			});// .get(new ModelResourceLocation("routerreborn:itemconduit", "cammo=true"));
	}

	public static void register(String modelResourcelocation) {
		if (!contains(modelResourcelocation))
			registered.add(new MyModelRenderer(modelResourcelocation, null));
	}

	public RenderRegistryClient() {

	}
}
