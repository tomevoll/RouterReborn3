package com.tomevoll.routerreborn.renderer;

import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.tomevoll.routerreborn.ModBlocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import com.mojang.math.Vector3f;

public class BarrelItemBlockInventoryRenderer extends BlockEntityWithoutLevelRenderer {

	static BakedModel		barrelT1;
	static BakedModel		barrelT2;
	static BakedModel		barrelT3;
	static Font		font				= null;
	static Minecraft		mc					= null;
	static ItemRenderer		renderer			= null;
	static RenderType		rendertype			= null;
	private final String	INFINITY			= "\u221E";
	private final int		MAX_STRING_WIDTH	= 85;

	private void add(IVertexBuilder renderer, MatrixStack stack, float x, float y, float z, float u, float v, int combinedLight, int combinedOverlay) {
		renderer.vertex(stack.getLast().getMatrix(), x, y, z).color(1.0f, 1.0f, 1.0f, 1.0f).uv(u, v)
				// .lightmap(0, 240)
				.lightmap(combinedLight).overlay(combinedOverlay).normal(0, 0, 1).endVertex();
	}

	@SuppressWarnings("deprecation")
	@Override
	public void renderByItem(ItemStack stack, ItemTransforms.TransformType p_239207_2_, MatrixStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
		if (mc == null)
			mc = Minecraft.getInstance();

		if (font == null)
			font = mc.font;

		if (barrelT1 == null)
			barrelT1 = mc.getBlockRenderer().getBlockModel(ModBlocks.BLOCK_BARREL_T1.defaultBlockState());
		if (barrelT2 == null)
			barrelT2 = mc.getBlockRenderer().getBlockModel(ModBlocks.BLOCK_BARREL_T2.defaultBlockState());
		if (barrelT3 == null)
			barrelT3 = mc.getBlockRenderer().getBlockModel(ModBlocks.BLOCK_BARREL_T3.defaultBlockState());

		final int tier = stack.getItem() == ModBlocks.ITEM_BARREL_T1.getItem() ? 1 : stack.getItem() == ModBlocks.ITEM_BARREL_T2.getItem() ? 2 : 3;
		if (rendertype == null)
			rendertype = ItemBlockRenderTypes.getRenderType(stack, false);

		matrixStack.pushPose();
		// RenderSystem._disableAlphaTest();;
		if (renderer == null)
			renderer = mc.getItemRenderer();
		renderer.renderModelLists(tier == 1 ? barrelT1 : tier == 2 ? barrelT2 : barrelT3, stack, combinedLight, combinedOverlay, matrixStack, buffer.getBuffer(rendertype));

		matrixStack.popPose();

		// GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		if (stack.getTagElement("BlockEntityTag") != null) {

			final CompoundTag	nbt			= stack.getTagElement("BlockEntityTag");

			final CompoundTag	itemslot	= nbt.getCompound("slot");
			final ItemStack		slot		= ItemStack.read(itemslot);
			final boolean		isEmpty		= slot.isEmpty();
			final int			itemCount	= nbt.getInt("itemcount");
			final boolean		locked		= nbt.getBoolean("locked");

			matrixStack.pushPose();

			matrixStack.translate(.5f, .5f, 0.5f);
			matrixStack.translate(0, 0, -0.45f);
			matrixStack.scale(.55f, .55f, .01f);
			matrixStack.pushPose();
			matrixStack.rotate(Vector3f.YP.rotationDegrees(180));

			final int	stacks	= (int) Math.floor(itemCount / slot.getMaxStackSize());
			final int	items	= itemCount - (stacks * slot.getMaxStackSize());

			if (!isEmpty) {
				RenderSystem._pushLightingAttributes();
				TileBarrelRenderer.renderFastItem(slot, matrixStack, buffer, combinedLight, combinedOverlay, Direction.NORTH, 0, 1);
				RenderSystem._popAttributes();
			}

			// GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);

			if (!isEmpty)
				this.renderFloatingText(font, "(" + stacks + " * " + slot.getMaxStackSize() + ") " + items, matrixStack, combinedOverlay, combinedLight);
			matrixStack.translate(0, -1.4f, 0f);
			if (!isEmpty)
				this.renderTextWithResize(font, slot.getDisplayName().getString(), matrixStack, combinedOverlay, combinedLight);
			// GL11.glPopAttrib();
			if (locked)
				this.renderLock(matrixStack, combinedLight, combinedOverlay, buffer);

			matrixStack.popPose();
			matrixStack.popPose();

			Minecraft.getInstance().getTextureManager().bindTexture(TextureAtlas.LOCATION_PARTICLES);
			RenderSystem._color4f(1f, 1f, 1f, 1f);

			// RenderSystem._disableLighting();
		}
		// GL11.glPopAttrib();

		// if(p_239207_2_ != TransformType.FIXED)
		// RenderHelper.turnOff();

		// RenderSystem._enableBlend();
	}

	private void renderLock(MatrixStack matrix, int combinedLight, int combinedOverlay, MultiBufferSource buffer) {

		matrix.pushPose();
		GL11.glPushMatrix();

		matrix.translate(0.6, 2.04F, 4.9f);
		@SuppressWarnings("deprecation")
		final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).map(TileBarrelRenderer.lockIcon);

		matrix.scale(.2f, .2f, .2f);

		final IVertexBuilder builder = buffer.getBuffer(RenderType.cutout());

		this.add(builder, matrix, 0, 0, 1, sprite.getU1(), sprite.getV1(), combinedLight, combinedOverlay);
		this.add(builder, matrix, 1, 0, 1, sprite.getU0(), sprite.getV1(), combinedLight, combinedOverlay);
		this.add(builder, matrix, 1, 1, 1, sprite.getU0(), sprite.getV0(), combinedLight, combinedOverlay);
		this.add(builder, matrix, 0, 1, 1, sprite.getU1(), sprite.getV0(), combinedLight, combinedOverlay);

		GL11.glPopMatrix();
		matrix.popPose();

	}

	private void renderFloatingText(Font font, String text, MatrixStack matrix, int combinedLight, int combinedOverlay) {
		matrix.pushPose();

		int stringWidth = font.width(text);

		matrix.rotate(Vector3f.YP.rotationDegrees(180));
		matrix.rotate(Vector3f.ZP.rotationDegrees(180));
		matrix.translate(0.0f, -.85F, -5.2f);

		if (stringWidth >= this.MAX_STRING_WIDTH) {
			// text is about to go off the barrel
			text = this.INFINITY;
			stringWidth = font.width(text);

			matrix.scale(0.02F, 0.02F, 0);
		} else
			matrix.scale(0.02F, 0.02F, 0);

		final MultiBufferSource.Impl irendertypebuffer$impl = MultiBufferSource.immediateWithBuffers(Tesselator.getInstance().getBuffer());
		font.drawInBatch(text, -stringWidth / 2, 2, 0xFFFFFF, false, matrix.getLast().getMatrix(), irendertypebuffer$impl, false, combinedLight, combinedOverlay, false);
		irendertypebuffer$impl.end();

		matrix.popPose();

	}

	private void renderTextWithResize(Font font, String text, MatrixStack matrix, int combinedLight, int combinedOverlay) {
		if (text != null) {
			matrix.pushPose();

			final int stringWidth = font.width(text);
			matrix.translate(0.0f, .74F, 5.1f);
			final float scale = Math.min(1.5F / (stringWidth + 10), 0.02F);
			matrix.rotate(Vector3f.YP.rotationDegrees(180));
			matrix.rotate(Vector3f.ZP.rotationDegrees(180));
			matrix.scale(scale, scale, 1);
			matrix.translate(0, -(scale * 200f), 0);

			final MultiBufferSource.Impl irendertypebuffer$impl = MultiBufferSource.immediateWithBuffers(Tesselator.getInstance().getBuffer());
			font.drawInBatch(text, -stringWidth / 2, 2, 0xFFFFFF, false, matrix.getLast().getMatrix(), irendertypebuffer$impl, false, combinedLight, combinedOverlay, false);
			irendertypebuffer$impl.end();

			matrix.popPose();

		}
	}

}
