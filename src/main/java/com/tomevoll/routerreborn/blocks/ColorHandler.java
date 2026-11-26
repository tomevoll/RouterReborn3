package com.tomevoll.routerreborn.blocks;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.iface.ICammo;
import com.tomevoll.routerreborn.tileentity.TileConduit;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelDataManager;

/**
 * Client only. Tints camouflaged conduits like their camouflage block (grass, leaves, ...): every tint layer of a conduit
 * forwards to the same tint layer of the camouflage block. 26.x uses per-layer {@link BlockTintSource}s instead of
 * BlockColor; the camouflage state is read from the conduit's model data (or the block entity as fallback) instead of the
 * old state->state map that the baked model filled in.
 */
public final class ColorHandler {
	/** Highest tint index (+1) forwarded to the camouflage block. Vanilla blocks use at most 2. */
	private static final int TINT_LAYERS = 4;

	private ColorHandler() {
	}

	public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
		final List<BlockTintSource> layers = new ArrayList<>(TINT_LAYERS);
		for (int i = 0; i < TINT_LAYERS; i++)
			layers.add(new CamoTint(i));
		event.register(List.copyOf(layers), ModBlocks.ITEM_CONDUIT_BLOCK.get(), ModBlocks.ENERGY_CONDUIT_BLOCK.get(), ModBlocks.ROUTER_CONDUIT_BLOCK.get());
	}

	static @Nullable BlockState camoAt(BlockAndTintGetter level, BlockPos pos) {
		final ModelDataManager manager = level.getModelDataManager();
		if (manager != null) {
			final ModelData data = manager.getAt(pos);
			if (data != null && data.has(TileConduit.BLOCKSTATE))
				return data.get(TileConduit.BLOCKSTATE);
		}
		final BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof final ICammo cammo && cammo.hasCammo())
			return cammo.getCammo();
		return null;
	}

	private record CamoTint(int layer) implements BlockTintSource {
		@Override
		public int color(BlockState state) {
			return -1;
		}

		@Override
		public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
			final BlockState camo = camoAt(level, pos);
			if (camo == null || camo.getBlock() == state.getBlock())
				return -1;
			final BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(camo, this.layer);
			return source == null ? -1 : source.colorInWorld(camo, level, pos);
		}
	}
}
