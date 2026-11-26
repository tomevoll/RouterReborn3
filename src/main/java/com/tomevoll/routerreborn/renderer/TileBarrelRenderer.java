package com.tomevoll.routerreborn.renderer;

import javax.annotation.Nonnull;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.tomevoll.routerreborn.Config;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;

import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import com.mojang.math.Matrix3f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class TileBarrelRenderer<T extends BlockEntity> extends BlockEntityRenderer<T> {

	static final Quaternion					EAST			= Vector3f.YP.rotationDegrees(-90);
	static Font						font			= null;
	public static final ResourceLocation	lockIcon		= new ResourceLocation("routerreborn", "blocks/lockgray");
	static Minecraft						mc				= null;
	static TextureAtlasSprite				sprite			= null;
	static final float						renderDistance	= 20f;
	static final Quaternion					NORTH			= Vector3f.YP.rotationDegrees(0);
	static final Quaternion					SOUTH			= Vector3f.YP.rotationDegrees(180);
	static final Quaternion					WEST			= Vector3f.YP.rotationDegrees(90);
	static final Quaternion					ZROT			= Vector3f.ZP.rotationDegrees(180);

	static void renderFastItem(@Nonnull ItemStack itemStack, MatrixStack matrix, MultiBufferSource buffer, int combinedLight, int combinedOverlay, Direction side, float partialTickTime, float alpha) {
		if (mc == null)
			mc = Minecraft.getInstance();

		final ItemRenderer renderItem = mc.getItemRenderer();
		matrix.pushPose();
		final Consumer<MultiBufferSource> finish = (MultiBufferSource buf) -> {
			if (buf instanceof MultiBufferSource.Impl)
				((MultiBufferSource.Impl) buf).end();
		};

		try {

			final BakedModel	itemModel	= renderItem.getModel(itemStack, null, null);
			final boolean		render3D	= itemModel.isGui3d();
			finish.accept(buffer);

			if (render3D)
				Lighting.setupFor3DItems();
			else
				Lighting.setupForFlatItems();
			// Matrix3f oldNormal = matrix.getLast().normal().copy();
			matrix.getLast().normal().set(Matrix3f.createScaleMatrix(1, -1, 1));
			// RenderSystem._color4f(1, 1, 1, alpha);
			renderItem.renderItem(itemStack, ItemTransforms.TransformType.GUI, false, matrix, buffer, combinedLight, combinedOverlay, itemModel);
			// matrix.getLast().normal().set(oldNormal);
			finish.accept(buffer);
		} catch (final Exception e) {
		}
		matrix.popPose();
	}

	public static void renderItem(ItemRenderer renderer, ItemStack itemStackIn, ItemTransforms.TransformType transformTypeIn, boolean leftHand, MatrixStack matrixStackIn, MultiBufferSource bufferIn, int combinedLightIn,
			int combinedOverlayIn, BakedModel modelIn) {
		if (!itemStackIn.isEmpty()) {
			matrixStackIn.pushPose();
			final boolean flag = transformTypeIn == ItemTransforms.TransformType.GUI || transformTypeIn == ItemTransforms.TransformType.GROUND || transformTypeIn == ItemTransforms.TransformType.FIXED;
			if (itemStackIn.getItem() == Items.TRIDENT && flag)
				modelIn = renderer.getItemModelShaper().getModelManager().getModel(new ModelResourceLocation("minecraft:trident#inventory"));

			modelIn = net.minecraftforge.client.ForgeHooksClient.handleCameraTransforms(matrixStackIn, modelIn, transformTypeIn, leftHand);

			matrixStackIn.translate(-0.5D, -0.5D, -0.5D);
			if (!modelIn.isCustomRenderer() && (itemStackIn.getItem() != Items.TRIDENT || flag)) {
				boolean flag1;
				if (transformTypeIn != ItemTransforms.TransformType.GUI && !transformTypeIn.firstPerson() && itemStackIn.getItem() instanceof BlockItem) {
					final Block block = ((BlockItem) itemStackIn.getItem()).getBlock();
					flag1 = !(block instanceof HalfTransparentBlock) && !(block instanceof StainedGlassPaneBlock);
				} else
					flag1 = true;
				if (modelIn.isLayered())
					net.minecraftforge.client.ForgeHooksClient.drawItemLayered(renderer, modelIn, itemStackIn, matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn, flag1);
				else {
					final RenderType	rendertype	= RenderType.translucentNoCrumbling();	// itemStackIn.hasEffect() ? RenderTypeLookup.getRenderType(itemStackIn, flag1) : flag1 ? RenderType.translucentNoCrumbling() :
					// RenderType.cutout();//
					// RenderTypeLookup.getRenderType(itemStackIn, flag1);
					IVertexBuilder		ivertexbuilder;
					if (itemStackIn.getItem() == Items.COMPASS && itemStackIn.hasEffect()) {
						matrixStackIn.pushPose();
						final MatrixStack.Entry matrixstack$entry = matrixStackIn.getLast();

						matrixstack$entry.getMatrix().mul(0.5F);

						if (flag1)
							ivertexbuilder = ItemRenderer.getCompassFoilBufferDirect(bufferIn, rendertype, matrixstack$entry);
						else
							ivertexbuilder = ItemRenderer.getCompassFoilBuffer(bufferIn, rendertype, matrixstack$entry);

						matrixStackIn.popPose();
					} else if (flag1)
						ivertexbuilder = ItemRenderer.getFoilBufferDirect(bufferIn, rendertype, true, itemStackIn.hasEffect());
					else
						ivertexbuilder = ItemRenderer.getBuffer(bufferIn, rendertype, true, itemStackIn.hasEffect());

					renderer.renderModelLists(modelIn, itemStackIn, combinedLightIn, combinedOverlayIn, matrixStackIn, ivertexbuilder);

				}
			} else
				itemStackIn.getItem().getItemStackTileEntityRenderer().renderByItem(itemStackIn, transformTypeIn, matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn);

			matrixStackIn.popPose();
		}
	}

	Function<ResourceLocation, TextureAtlasSprite>	atlas		= null;

	Quaternion										rotation	= Vector3f.YP.rotationDegrees(0);

	public TileBarrelRenderer(BlockEntityRenderDispatcher rendererDispatcherIn) {
		super(rendererDispatcherIn);

	}

	private void add(IVertexBuilder renderer, MatrixStack stack, float x, float y, float z, float u, float v, int combinedLight, int combinedOverlay, float alpha) {
		renderer.vertex(stack.getLast().getMatrix(), x, y, z).color(1.0f, 1.0f, 1.0f, alpha).uv(u, v)
				// .lightmap(0, 240)
				.lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
	}

	@SuppressWarnings("deprecation")
	@Override
	public void render(T tileEntityIn, float partialTicks, MatrixStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
		boolean didRender = false;
		if (mc == null)
			mc = Minecraft.getInstance();
		if (font == null)
			font = mc.font;

		final TileEntityBarrel tile = (TileEntityBarrel) tileEntityIn;
		if (tile == null)
			return;
		final ItemStack stack = tile == null ? ItemStack.EMPTY : tile.slot;

		if (stack.isEmpty() && !tile.locked)
			return;

		final Player	player		= mc.player;
		final BlockPos		blockPos	= tile.getBlockPos().add(.5, .5, .5);
		final double		distance	= Math.sqrt(blockPos.distSqr(player.blockPosition()));

		if (distance > renderDistance)
			return;

		final Direction dir = tile.getDir();// .getBlockState().get(BlockBarrel.FACING);

		switch (dir) {
		case NORTH:
			this.rotation = NORTH;
			break;
		case WEST:
			this.rotation = WEST;
			break;
		case SOUTH:
			this.rotation = SOUTH;
			break;
		case EAST:
			this.rotation = EAST;
			break;
		default:
			break;
		}

		final boolean stackEmpty = stack.isEmpty();

		matrixStack.translate(.5f, .5f, 0.5f);
		matrixStack.rotate(this.rotation);
		matrixStack.translate(0, 0, -0.45f);
		matrixStack.scale(.55f, .55f, .01f);
		matrixStack.pushPose();

		float alpha = 1.0f;
		if (distance > renderDistance - 5f)
			alpha = Math.max(1f - (float) ((distance - (renderDistance - 5f)) / 6), 0.05f);

		if (tile.locked && distance < renderDistance) {
			matrixStack.rotate(SOUTH);
			matrixStack.pushPose();
			matrixStack.translate(0, -1.4f, 0f);
			this.renderLock(matrixStack, combinedLight, combinedOverlay, buffer, alpha);
			didRender = true;
			matrixStack.popPose();

		}

		if (stackEmpty) {
			matrixStack.popPose();
			return;

		}

		if (!tile.locked)
			matrixStack.rotate(SOUTH);

		if (distance < renderDistance) {

			final MapItemSavedData mapdata = MapItem.getMapData(stack, tile.getLevel());

			if (mapdata != null) {

				matrixStack.pushPose();
				matrixStack.rotate(Vector3f.ZP.rotationDegrees(180.0F));
				matrixStack.scale(0.0078125F, 0.0078125F, 0.0078125F);
				matrixStack.translate(64f, -64f, 0);
				matrixStack.rotate(SOUTH);
				mc.gameRenderer.getMapRenderer().render(matrixStack, buffer, mapdata, true, combinedLight);
				matrixStack.popPose();

			} else {
				RenderSystem._pushLightingAttributes();
				renderFastItem(stack, matrixStack, buffer, combinedLight, combinedOverlay, Direction.NORTH, 0, alpha);
				RenderSystem._popAttributes();
			}
			didRender = true;

			if (Config.RENDERING.AlternativeRenderBarrel.get() == true) {
				alpha = tile.textAlpha;
				if (alpha <= 0.01f) {
					matrixStack.popPose();
					return;
				}
			}

			final Consumer<MultiBufferSource> finish = (MultiBufferSource buf) -> {
				if (buf instanceof MultiBufferSource.Impl)
					((MultiBufferSource.Impl) buf).end();
			};

			try {

				final MultiBufferSource.Impl irendertypebuffer$impl = MultiBufferSource.immediateWithBuffers(Tesselator.getInstance().getBuffer());
				didRender = true;
				String	text		= tile.getRenderTextTop();
				int		stringWidth	= font.width(text);
				matrixStack.pushPose();
				matrixStack.rotate(SOUTH);
				matrixStack.rotate(ZROT);
				matrixStack.translate(0.0f, -.82F, -5.2f);
				matrixStack.scale(0.02F, 0.02F, 1);

				this.renderFloatingText(text, stringWidth, null, 0, matrixStack, irendertypebuffer$impl, combinedLight, Direction.DOWN, alpha);

				matrixStack.popPose();

				matrixStack.translate(0, -1.4f, 0f);

				matrixStack.pushPose();
				text = tile.getRenderTextItemNAme();
				stringWidth = font.width(text);
				matrixStack.translate(0.0f, .71F, 5.2f);
				final float scale = Math.min(1.5F / (stringWidth + 10), 0.02F);
				matrixStack.rotate(SOUTH);
				matrixStack.rotate(ZROT);
				matrixStack.scale(scale, scale, 1);
				matrixStack.translate(0, -(scale * 200f), 0);
				this.renderFloatingText(text, stringWidth, null, 0, matrixStack, irendertypebuffer$impl, combinedLight, Direction.DOWN, alpha);

				matrixStack.popPose();

				irendertypebuffer$impl.end();
				finish.accept(buffer);
			} catch (final Exception e) {
			}

		}

		matrixStack.popPose();
		if (didRender) {

		}
	}

	@SuppressWarnings("deprecation")
	private void renderLock(MatrixStack matrix, int combinedLight, int combinedOverlay, MultiBufferSource buffer, float alpha) {
		// matrix.pushPose();

		if (this.textureAtlas == null) {
			this.textureAtlas = mc.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
			sprite = this.textureAtlas.map(lockIcon);
		}
		final Consumer<MultiBufferSource> finish = (MultiBufferSource buf) -> {
			if (buf instanceof MultiBufferSource.Impl)
				((MultiBufferSource.Impl) buf).end();
		};

		try {
			finish.accept(buffer);

			matrix.translate(0.6, 2.04F, 4.9f);
			matrix.scale(.2f, .2f, .2f);

			final IVertexBuilder builder = buffer.getBuffer(RenderType.cutout());

			this.add(builder, matrix, 0, 0, 1, sprite.getU1(), sprite.getV1(), combinedLight, combinedOverlay, alpha);
			this.add(builder, matrix, 1, 0, 1, sprite.getU0(), sprite.getV1(), combinedLight, combinedOverlay, alpha);
			this.add(builder, matrix, 1, 1, 1, sprite.getU0(), sprite.getV0(), combinedLight, combinedOverlay, alpha);
			this.add(builder, matrix, 0, 1, 1, sprite.getU1(), sprite.getV0(), combinedLight, combinedOverlay, alpha);

			finish.accept(buffer);
		} catch (final Exception e) {
		}
		// matrix.popPose();
	}

	private void renderFloatingText(String text, float stringWidth, BlockState state, int slot, MatrixStack matrix, MultiBufferSource buffer, int combinedLight, Direction side, float alpha) {
		if (text == null || text.isEmpty())
			return;

		// int textWidth = font.width(text);
		final int color = (int) (255 * alpha) << 24 | 255 << 16 | 255 << 8 | 255;
		font.drawInBatch(text, -stringWidth / 2f, 0.5f, color, false, matrix.getLast().getMatrix(), buffer, false, 0, combinedLight, false);

	}

}
