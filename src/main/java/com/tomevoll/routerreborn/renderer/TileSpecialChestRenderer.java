package com.tomevoll.routerreborn.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.tomevoll.routerreborn.ModBlocks;
import com.tomevoll.routerreborn.blocks.BlockChest;
import com.tomevoll.routerreborn.tileentity.TileSpecialChest;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.DoubleBlockCombiner.NeighborCombineResult;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Vector3f;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TileSpecialChestRenderer<T extends BlockEntity & LidBlockEntity> extends BlockEntityRenderer<T> {

	public static final ResourceLocation	TEXTURE_NORMAL	= new ResourceLocation("routerreborn", "blocks/echest");
	private final ModelPart				leftBottom;
	private final ModelPart				leftLatch;
	private final ModelPart				leftLid;
	private final ModelPart				rightBottom;
	private final ModelPart				rightLatch;
	private final ModelPart				rightLid;
	private final ModelPart				singleBottom;
	private final ModelPart				singleLatch;
	private final ModelPart				singleLid;

	public TileSpecialChestRenderer(BlockEntityRenderDispatcher rendererDispatcherIn) {
		super(rendererDispatcherIn);
		this.bottom = new ModelPart(64, 64, 0, 19);
		this.bottom.addBox(1.0F, 0.0F, 1.0F, 14.0F, 10.0F, 14.0F, 0.0F);
		this.lid = new ModelPart(64, 64, 0, 0);
		this.lid.addBox(1.0F, 0.0F, 0.0F, 14.0F, 5.0F, 14.0F, 0.0F);
		this.lid.y = 9.0F;
		this.lid.z = 1.0F;
		this.lock = new ModelPart(64, 64, 0, 0);
		this.lock.addBox(7.0F, -1.0F, 15.0F, 2.0F, 4.0F, 1.0F, 0.0F);
		this.lock.y = 8.0F;
		this.doubleLeftBottom = new ModelPart(64, 64, 0, 19);
		this.doubleLeftBottom.addBox(1.0F, 0.0F, 1.0F, 15.0F, 10.0F, 14.0F, 0.0F);
		this.doubleLeftLid = new ModelPart(64, 64, 0, 0);
		this.doubleLeftLid.addBox(1.0F, 0.0F, 0.0F, 15.0F, 5.0F, 14.0F, 0.0F);
		this.doubleLeftLid.y = 9.0F;
		this.doubleLeftLid.z = 1.0F;
		this.doubleLeftLock = new ModelPart(64, 64, 0, 0);
		this.doubleLeftLock.addBox(15.0F, -1.0F, 15.0F, 1.0F, 4.0F, 1.0F, 0.0F);
		this.doubleLeftLock.y = 8.0F;
		this.doubleRightBottom = new ModelPart(64, 64, 0, 19);
		this.doubleRightBottom.addBox(0.0F, 0.0F, 1.0F, 15.0F, 10.0F, 14.0F, 0.0F);
		this.doubleRightLid = new ModelPart(64, 64, 0, 0);
		this.doubleRightLid.addBox(0.0F, 0.0F, 0.0F, 15.0F, 5.0F, 14.0F, 0.0F);
		this.doubleRightLid.y = 9.0F;
		this.doubleRightLid.z = 1.0F;
		this.doubleRightLock = new ModelPart(64, 64, 0, 0);
		this.doubleRightLock.addBox(0.0F, -1.0F, 15.0F, 1.0F, 4.0F, 1.0F, 0.0F);
		this.doubleRightLock.y = 8.0F;
	}
//	private final ChestModel				simpleChest		= new ChestModel();

	// public TileSpecialChestRenderer() {

//	}

	protected Material getMaterial(T tileEntity, ChestType chestType) {
		return new Material(Sheets.CHEST_SHEET, TEXTURE_NORMAL);
		// return Sheets.chestMaterial("/blocks/echest.png");

	}

	@Override
	public void render(T tileEntityIn, float partialTicks, MatrixStack matrixStackIn, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
		final Level		world	= tileEntityIn.getLevel();
		final boolean	flag	= world != null;
		GlStateManager._enableDepthTest();
		GlStateManager._depthFunc(515);
		GlStateManager._depthMask(true);
		final BlockState	blockstate	= tileEntityIn.hasLevel() ? tileEntityIn.getBlockState() : ModBlocks.SPECIALCHEST_BLOCK.defaultBlockState().setValue(BlockChest.FACING, Direction.SOUTH);
		final Block			block		= blockstate.getBlock();
		final ChestType		chesttype	= ChestType.SINGLE;

		if (block instanceof BlockChest) {

			matrixStackIn.pushPose();
			final float f = blockstate.get(BlockChest.FACING).toYRot();
			matrixStackIn.translate(0.5D, 0.5D, 0.5D);
			matrixStackIn.rotate(Vector3f.YP.rotationDegrees(-f));
			matrixStackIn.translate(-0.5D, -0.5D, -0.5D);
			ICallbackWrapper<? extends TileSpecialChest> icallbackwrapper;
			if (flag)
				icallbackwrapper = BlockChest.combine(blockstate, world, tileEntityIn.getBlockPos(), true);
			else
				icallbackwrapper = DoubleBlockCombiner.ICallback::acceptNone;

			float f1 = icallbackwrapper.map(BlockChest.opennessCombiner(tileEntityIn)).get(partialTicks);
			f1 = 1.0F - f1;
			f1 = 1.0F - f1 * f1 * f1;
			icallbackwrapper.map(new BrightnessCombiner<>()).applyAsInt(combinedLightIn);

			final Material	rendermaterial	= this.getMaterial(tileEntityIn, chesttype);
			final IVertexBuilder	ivertexbuilder	= rendermaterial.getBuffer(bufferIn, RenderType::entityCutout);

			// this.bindTexture(TEXTURE_NORMAL);
			// renderDispatcher.textureManager.bindTexture(TEXTURE_NORMAL);
			if (chesttype != ChestType.LEFT)
				this.render(matrixStackIn, ivertexbuilder, this.lid, this.lock, this.bottom, f1, combinedLightIn, combinedOverlayIn);
			matrixStackIn.popPose();

		}
	}

	private void render(MatrixStack matrixStackIn, IVertexBuilder bufferIn, ModelPart chestLid, ModelPart chestLatch, ModelPart chestBottom, float lidAngle, int combinedLightIn, int combinedOverlayIn) {
		chestLid.xRot = -(lidAngle * ((float) Math.PI / 2F));
		chestLatch.xRot = chestLid.xRot;
		chestLid.render(matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn);
		chestLatch.render(matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn);
		chestBottom.render(matrixStackIn, bufferIn, combinedLightIn, combinedOverlayIn);
	}

	/*
	 * private ChestModel getChestModel(T tileEntityIn, int destroyStage, boolean doubleChest) { ResourceLocation resourcelocation; if (destroyStage >= 0) { resourcelocation = DESTROY_STAGES[destroyStage]; } else { resourcelocation =
	 * TEXTURE_NORMAL; }
	 *
	 * this.bindTexture(resourcelocation); return this.simpleChest; }
	 */
	/*
	 * private void applyLidRotation(T p_199346_1_, float p_199346_2_, ChestModel p_199346_3_) { float f = ((LidBlockEntity) p_199346_1_).getOpenNess(p_199346_2_); f = 1.0F - f; f = 1.0F - f * f * f; p_199346_3_.getLid().xRot = -(f *
	 * ((float) Math.PI / 2F)); }
	 */
}