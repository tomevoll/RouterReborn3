package com.tomevoll.routerreborn.renderer;

import java.util.function.Consumer;
import java.util.function.Function;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.tomevoll.routerreborn.gui.block.modules.IGuiRangeSelectTile;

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

public class TileAreaRenderer<T extends BlockEntity> extends BlockEntityRenderer<T> {
	public static final ResourceLocation AREA_TINT = new ResourceLocation("routerreborn", "blocks/areatint");

	private void renderBlockBounding(MatrixStack matrix, IVertexBuilder builder, IGuiRangeSelectTile b, int combinedLight, int combinedOverlay) {
		if (b == null)
			return;

		final float	sizex	= (b.getRange(Direction.WEST) + b.getRange(Direction.EAST)) + 1 + 0.002f;
		final float	sizez	= b.getRange(Direction.NORTH) + b.getRange(Direction.SOUTH) + 1 + 0.002f;
		final float	sizey	= 1.002f;

		final float	x		= -0.001f, y = -0.001f, z = -0.001f;
		matrix.translate(-b.getRange(Direction.WEST), b.getOffsetY(), -b.getRange(Direction.NORTH));

		final float	opacity	= 0.6f;		// * ((float)combinedLight / 15728880f);

		final float	red		= 0;
		final float	green	= (1.0f);	// * ((float)combinedLight / 15728880f);
		final float	blue	= 0;

		matrix.pushPose();

		builder.vertex(matrix.getLast().getMatrix(), x, y, z).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1)
				.endVertex();

		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y, z).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1)
				.endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		builder.vertex(matrix.getLast().getMatrix(), x, y, z).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z + sizez).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV0()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1)
				.endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z).color(red, green, blue, opacity).uv(this.sprite.getU0(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z).color(red, green, blue, opacity).uv(this.sprite.getU1(), this.sprite.getV1()).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		matrix.popPose();
	}

	private static void renderBlockOutline(MatrixStack matrix, IVertexBuilder builder, IGuiRangeSelectTile b, int combinedLight, int combinedOverlay) {
		if (b == null)
			return;

		final float	sizex	= (b.getRange(Direction.WEST) + b.getRange(Direction.EAST)) + 1 + 0.0002f;
		final float	sizez	= b.getRange(Direction.NORTH) + b.getRange(Direction.SOUTH) + 1 + 0.0002f;
		final float	sizey	= 1.004f;

		final float	x		= -0.0001f, y = -0.0001f, z = -0.0001f;
		RenderSystem._lineWidth(1f);
		final float	opacity	= 0.4f;
		final float	red		= 0;
		final float	green	= (0.2f);
		final float	blue	= 0;

		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		// BOTTOM
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		// Edge 1
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		// Edge 2
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x + sizex, y + sizey, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		// Edge 3
		builder.vertex(matrix.getLast().getMatrix(), x, y, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z + sizez).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

		// Edge 4
		builder.vertex(matrix.getLast().getMatrix(), x, y, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
		builder.vertex(matrix.getLast().getMatrix(), x, y + sizey, z).color(red, green, blue, opacity).lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();

	}

	public Function<ResourceLocation, TextureAtlasSprite>	atlas	= null;

	public TextureAtlasSprite								sprite	= null;

	public TileAreaRenderer(BlockEntityRenderDispatcher rendererDispatcherIn) {
		super(rendererDispatcherIn);

	}

	@Override
	public boolean shouldRenderOffScreen(T te) {
		return true; // super.shouldRenderOffScreen(te);
	}

	@SuppressWarnings("deprecation")
	@Override
	public void render(T tileEntityIn, float partialTicks, MatrixStack matrix, MultiBufferSource buffer2, int combinedLight, int combinedOverlay) {

		if (this.textureAtlas == null) {
			this.textureAtlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
			this.sprite = this.textureAtlas.apply(AREA_TINT);
		}

		final IGuiRangeSelectTile tile = (IGuiRangeSelectTile) tileEntityIn;
		if (tile.getShowRange()) {
			matrix.pushPose();

			final Consumer<MultiBufferSource> finish = (MultiBufferSource buf) -> {
				if (buf instanceof MultiBufferSource.Impl)
					((MultiBufferSource.Impl) buf).end();
			};
			try {
				finish.accept(buffer2);
				final IVertexBuilder builder = buffer2.getBuffer(RenderType.translucent());
				renderBlockBounding(matrix, builder, tile, combinedLight, combinedOverlay);
				finish.accept(buffer2);

				matrix.pushPose();
				final IVertexBuilder builder2 = buffer2.getBuffer(RenderType.lines());
				renderBlockOutline(matrix, builder2, tile, combinedLight, combinedOverlay);

				matrix.popPose();
			} catch (final Exception e) {
			}

			RenderSystem._disableAlphaTest();
			matrix.popPose();

		}

	}

}
