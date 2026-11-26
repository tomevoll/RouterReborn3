package com.tomevoll.routerreborn.renderer;

import java.util.function.Consumer;
import java.util.function.Function;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.tomevoll.routerreborn.iface.ICammo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Vector3f;

public class TileCammoRenderer<T extends BlockEntity> extends BlockEntityRenderer<T> {
	public static final ResourceLocation			BLANK	= new ResourceLocation("routerreborn", "blocks/blank");

	Function<ResourceLocation, TextureAtlasSprite>	atlas	= null;
	TextureAtlasSprite								sprite	= null;

	public TileCammoRenderer(BlockEntityRenderDispatcher rendererDispatcherIn) {
		super(rendererDispatcherIn);

	}

	private void add(IVertexBuilder renderer, MatrixStack stack, float x, float y, float z, float u, float v, int combinedLight, int combinedOverlay, float alpha) {
		renderer.vertex(stack.getLast().getMatrix(), x, y, z).color(1.0f, 1.0f, 1.0f, alpha).uv(u, v)
				// .lightmap(0, 240)
				.lightmap(combinedLight).overlay(combinedOverlay).normal(0, 1, 0).endVertex();
	}

	@SuppressWarnings("deprecation")
	@Override
	public void render(T tileEntityIn, float partialTicks, MatrixStack matrix, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {

		if (tileEntityIn instanceof ICammo) {

			if (this.textureAtlas == null) {
				this.textureAtlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
				this.sprite = this.textureAtlas.map(BLANK);
			}

			final ICammo cammo = (ICammo) tileEntityIn;

			if (cammo.hasCammo() && !cammo.showCammo()) {
				// atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
				// sprite = atlas.map(BLANK);

				matrix.pushPose();
				final Consumer<MultiBufferSource>	finish	= (MultiBufferSource buf) -> {
																if (buf instanceof MultiBufferSource.Impl)
																	((MultiBufferSource.Impl) buf).end();
															};

				final float							alpha	= 0.5f;
				// Minecraft.getInstance().getTextureManager().bindTexture(TextureAtlas.LOCATION_BLOCKS);

				Minecraft.getInstance().getTextureManager().bindTexture(TextureAtlas.LOCATION_BLOCKS);
				// RenderSystem._disableTexture();
				// RenderSystem._enableCull();
				// RenderSystem._enableAlphaTest();
				try {
					finish.accept(buffer);
					// matrix.scale(.2f, .2f, .2f);
					final IVertexBuilder builder = buffer.getBuffer(RenderType.translucentNoCrumbling());

					// North
					if (cammo.shouldRender(Direction.NORTH))
						this.renderside(matrix, builder, combinedLight, combinedOverlay, alpha);

					// east
					matrix.translate(.5f, .5f, 0.5f);
					matrix.rotate(Vector3f.YP.rotationDegrees(90));
					matrix.translate(-.5f, -.5f, -0.5f);

					if (cammo.shouldRender(Direction.WEST))
						this.renderside(matrix, builder, combinedLight, combinedOverlay, alpha);

					// south
					matrix.translate(.5f, .5f, 0.5f);
					matrix.rotate(Vector3f.YP.rotationDegrees(90));
					matrix.translate(-.5f, -.5f, -0.5f);

					if (cammo.shouldRender(Direction.SOUTH))
						this.renderside(matrix, builder, combinedLight, combinedOverlay, alpha);

					// west
					matrix.translate(.5f, .5f, 0.5f);
					matrix.rotate(Vector3f.YP.rotationDegrees(90));
					matrix.translate(-.5f, -.5f, -0.5f);

					if (cammo.shouldRender(Direction.EAST))
						this.renderside(matrix, builder, combinedLight, combinedOverlay, alpha);

					// bottom
					matrix.translate(.5f, .5f, 0.5f);
					matrix.rotate(Vector3f.XP.rotationDegrees(90));
					matrix.translate(-.5f, -.5f, -0.5f);

					if (cammo.shouldRender(Direction.DOWN))
						this.renderside(matrix, builder, combinedLight, combinedOverlay, alpha);

					// top
					matrix.translate(.5f, .5f, 0.5f);
					matrix.rotate(Vector3f.XP.rotationDegrees(180));
					matrix.translate(-.5f, -.5f, -0.5f);

					if (cammo.shouldRender(Direction.UP))
						this.renderside(matrix, builder, combinedLight, combinedOverlay, alpha);

					finish.accept(buffer);
				} catch (final Exception e) {
				}

				// RenderSystem._enableCull();
				// RenderSystem._enableTexture();
				RenderSystem._disableAlphaTest();
				matrix.popPose();
			}

		}

	}

	public void renderside(MatrixStack matrix, IVertexBuilder builder, int combinedLight, int combinedOverlay, float alpha) {
		this.add(builder, matrix, 0, 0, 0, this.sprite.getU0(), this.sprite.getV0(), combinedLight, combinedOverlay, alpha);
		this.add(builder, matrix, 0, 1, 0, this.sprite.getU0(), this.sprite.getV1(), combinedLight, combinedOverlay, alpha);
		this.add(builder, matrix, 1, 1, 0, this.sprite.getU1(), this.sprite.getV1(), combinedLight, combinedOverlay, alpha);
		this.add(builder, matrix, 1, 0, 0, this.sprite.getU1(), this.sprite.getV1(), combinedLight, combinedOverlay, alpha);

	}

}
