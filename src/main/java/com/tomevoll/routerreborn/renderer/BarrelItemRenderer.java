package com.tomevoll.routerreborn.renderer;

import java.util.function.Consumer;

import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;

/**
 * Barrel item icon overlay (the old BarrelItemBlockInventoryRenderer): draws the stored item, count, name and lock on the
 * barrel front. Used as the "minecraft:special" part of a composite item model, on top of the normal barrel model.
 * Registered in {@link com.tomevoll.routerreborn.client.ClientSetup} as type {@code routerreborn:barrel_contents}.
 */
public class BarrelItemRenderer implements SpecialModelRenderer<BarrelItemRenderer.Contents> {

	/** What the stack says is inside (from minecraft:block_entity_data). */
	public record Contents(ItemStack item, int count, boolean locked) {
	}

	@Override
	public @Nullable Contents extractArgument(ItemStack stack) {
		final TypedEntityData<?> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
		if (data == null)
			return null;
		final CompoundTag tag = data.copyTagWithoutId();
		final boolean locked = tag.getBooleanOr("locked", false);
		final int count = tag.getIntOr("itemcount", 0);
		ItemStack item = ItemStack.EMPTY;
		final var level = Minecraft.getInstance().level;
		if (level != null && tag.get("slot") != null)
			item = ItemStack.CODEC.parse(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), tag.get("slot")).result().orElse(ItemStack.EMPTY);
		if (item.isEmpty() && !locked)
			return null;
		return new Contents(item, count, locked);
	}

	@Override
	public void submit(@Nullable Contents contents, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
		if (contents == null)
			return;
		final Minecraft mc = Minecraft.getInstance();
		final TileBarrelRenderer.State state = new TileBarrelRenderer.State();
		state.lightCoords = lightCoords;
		state.locked = contents.locked();
		state.empty = contents.item().isEmpty();
		state.alpha = 1f;
		state.textAlpha = 1f;
		if (!state.empty) {
			mc.getItemModelResolver().updateForTopItem(state.item, contents.item(), ItemDisplayContext.GUI, mc.level, null, 0);
			final int max = Math.max(1, contents.item().getMaxStackSize());
			final int stacks = contents.count() / max;
			state.textTop = "(" + stacks + " * " + max + ") " + (contents.count() - stacks * max);
			state.textName = contents.item().getHoverName().getString();
		}

		// same front transform as the placed barrel facing north
		poseStack.pushPose();
		poseStack.translate(0.5f, 0.5f, 0.5f);
		poseStack.translate(0, 0, -0.45f);
		poseStack.scale(0.55f, 0.55f, 0.01f);
		poseStack.rotateDegrees(Axis.YP, 180f);
		TileBarrelRenderer.submitFront(state, poseStack, collector, mc.font);
		poseStack.popPose();
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		output.accept(new Vector3f(0, 0, 0));
		output.accept(new Vector3f(1, 1, 1));
	}

	public record Unbaked() implements SpecialModelRenderer.Unbaked<Contents> {
		public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public BarrelItemRenderer bake(SpecialModelRenderer.BakingContext context) {
			return new BarrelItemRenderer();
		}
	}
}
