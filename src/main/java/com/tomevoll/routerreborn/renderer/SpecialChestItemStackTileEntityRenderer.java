package com.tomevoll.routerreborn.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.blocks.BlockChest;
import com.tomevoll.routerreborn.tileentity.TileSpecialChest;

import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SpecialChestItemStackTileEntityRenderer extends BlockEntityWithoutLevelRenderer {

	private static final TileSpecialChest							SPECIAL_CHEST	= new TileSpecialChest();
	private static final TileSpecialChestRenderer<TileSpecialChest>	specialRender	= new TileSpecialChestRenderer<TileSpecialChest>(null);

	@Override
	public void renderByItem(ItemStack stack, ItemTransforms.TransformType p_239207_2_, MatrixStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
		final Item item = stack.getItem();

		if (Block.byItem(item) instanceof BlockChest)
			// TileEntityRendererDispatcher.instance.renderItem(tileentity, matrixStack, buffer, combinedLight, combinedOverlay);
			// TileEntityRendererDispatcher.instance.renderAsItem(SPECIAL_CHEST);
			// boolean res = TileEntityRendererDispatcher.instance.renderItem(SPECIAL_CHEST, matrixStack, buffer, combinedLight, combinedOverlay);
			specialRender.render(SPECIAL_CHEST, 0, matrixStack, buffer, combinedLight, combinedOverlay);
		// RenderSystem._enableBlend();
		else
			super.renderByItem(stack, p_239207_2_, matrixStack, buffer, combinedLight, combinedOverlay);
	}

}
