package com.tomevoll.routerreborn.renderer;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tomevoll.routerreborn.RouterReborn;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * Special (six sided) chest: vanilla single chest model with the mod's chest texture.
 * <p>
 * The texture lives in {@code textures/entity/chest/echest.png}, so the vanilla chest atlas picks it up (no stitch event
 * needed any more). The same sprite is used by the item, which is a vanilla {@code minecraft:chest} special model (see
 * {@code items/specialchest.json}) - this replaces the old SpecialChestItemStackTileEntityRenderer.
 */
public class TileSpecialChestRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, TileSpecialChestRenderer.State> {
	public static final Identifier	TEXTURE	= Identifier.fromNamespaceAndPath(RouterReborn.MODID, "echest");
	private static final SpriteId	SPRITE	= Sheets.CHEST_MAPPER.apply(TEXTURE);

	private final SpriteGetter		sprites;
	private final ChestModel		model;

	public TileSpecialChestRenderer(BlockEntityRendererProvider.Context context) {
		this.sprites = context.sprites();
		this.model = new ChestModel(context.bakeLayer(ModelLayers.CHEST));
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		final BlockState blockState = blockEntity.getBlockState();
		state.facing = blockState.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? blockState.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.SOUTH;
		state.open = blockEntity instanceof final LidBlockEntity lid ? lid.getOpenNess(partialTicks) : 0f;
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(0.5f, 0.0f, 0.5f);
		poseStack.rotateDegrees(Axis.YP, -state.facing.toYRot());
		poseStack.translate(-0.5f, 0.0f, -0.5f);

		float open = 1.0f - state.open;
		open = 1.0f - open * open * open;

		collector.submitModel(this.model, open, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, SPRITE, this.sprites, 0);
		if (state.breakProgress != null)
			collector.order(1).submitCrumblingOverlay(this.model, open, poseStack, SPRITE.renderType(this.model.renderType()), state.lightCoords, OverlayTexture.NO_OVERLAY, -1,
					state.breakProgress);
		poseStack.popPose();
	}

	public static class State extends BlockEntityRenderState {
		public Direction	facing	= Direction.SOUTH;
		public float		open;
	}
}
