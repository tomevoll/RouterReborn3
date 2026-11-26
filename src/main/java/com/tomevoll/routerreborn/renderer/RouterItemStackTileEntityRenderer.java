package com.tomevoll.routerreborn.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.tomevoll.routerreborn.blocks.BlockRouter;
import com.tomevoll.routerreborn.tileentity.TileEntityRouter;

import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class RouterItemStackTileEntityRenderer extends BlockEntityWithoutLevelRenderer {

	private static final TileEntityRouter								ROUTER			= new TileEntityRouter();
	private static final TileSpecialRouterRenderer<TileEntityRouter>	specialRender	= new TileSpecialRouterRenderer<TileEntityRouter>(null);

	@Override
	public void renderByItem(ItemStack stack, ItemTransforms.TransformType p_239207_2_, MatrixStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {

		final Item item = stack.getItem();

		if (Block.byItem(item) instanceof BlockRouter)
			// TileEntityRendererDispatcher.instance.renderItem(tileentity, matrixStack, buffer, combinedLight, combinedOverlay);
			// TileEntityRendererDispatcher.instance.renderAsItem(SPECIAL_CHEST);
			// boolean res = TileEntityRendererDispatcher.instance.renderItem(SPECIAL_CHEST, matrixStack, buffer, combinedLight, combinedOverlay);
			specialRender.render(ROUTER, 0, matrixStack, buffer, combinedLight, combinedOverlay);
		else
			super.renderByItem(stack, p_239207_2_, matrixStack, buffer, combinedLight, combinedOverlay);
	}
}
