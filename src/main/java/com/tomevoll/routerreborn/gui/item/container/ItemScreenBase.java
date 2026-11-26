package com.tomevoll.routerreborn.gui.item.container;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tomevoll.routerreborn.gui.item.ItemGuiModuleBase;
import com.tomevoll.routerreborn.gui.widget.FlatButton;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.minecraft.network.chat.Component;

public class ItemScreenBase extends AbstractContainerScreen<ItemContainerBase> {

	static MultiBufferSource.Impl aTexture;

	public static void drawPlayerModel(MatrixStack matrixStack, int x, int y, float scale, float yaw, float pitch, LivingEntity entity) {

		matrixStack.pushPose();
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		// entity.setPos(x*2, y, 0);
		GL11.glEnable(GL11.GL_COLOR_MATERIAL);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glPushMatrix();
		matrixStack.translate(x, y, 200);
		// GL11.glScalef(scale, scale, scale);
		// GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
		final float	f2	= entity.yBodyRot;
		final float	f3	= entity.yRot;
		final float	f4	= entity.xRot;
		final float	f5	= entity.yHeadRotO;
		final float	f6	= entity.yHeadRot;
		// GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
		Lighting.turnBackOn();
		GlStateManager._enableTexture();
		// GlStateManager._activeTexture(aTexture);

		// GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
		matrixStack.rotate(new Quaternion(((float) Math.atan((pitch / 40.0F)) * 25.0F), 0, 180, true));
		// GL11.glRotatef(-((float) Math.atan(pitch / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
		entity.yBodyRot = (float) Math.atan(yaw / 40.0F) * 20.0F;
		entity.yRot = (float) Math.atan(yaw / 40.0F) * 40.0F;
		entity.xRot = entity.yRot; // pitch;// -((float) Math.atan(pitch / 40.0F)) * 20.0F;
		entity.yHeadRot = entity.yRot;
		entity.yHeadRotO = entity.yRot;
		// entity.lerpHeadTo((float) Math.atan(yaw / 40.0F) * 40.0F, (int) (((float) Math.atan(pitch / 40.0F)) * 20.0F));
		// GL11.glTranslatef(0.0F, (float) entity.getYOffset(), 0.0F);

		final BufferBuilder				buffer					= Tesselator.getInstance().getBuffer();
		// boolean te = buffer.building();

		final MultiBufferSource.Impl	irendertypebuffer$impl	= MultiBufferSource.immediateWithBuffers(buffer);
		final Minecraft					mc						= Minecraft.getInstance();

		mc.textureManager.bindTexture(InventoryMenu.BLOCK_ATLAS);

		// buffer.begin(glMode, VertexFormatElement.Usage.);
		// model.render(matrixStack, buffer, 0, 0, 1f, 1f, 1f, 1f);
		// CreeperRenderer creeper = (CreeperRenderer) Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(EntityType.CREEPER);// .render(entityIn, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
		// creeper.render((CreeperEntity)entity, entity.yRot, 0f, matrixStack, irendertypebuffer$impl, 1);
		// Minecraft.getInstance().getEntityRenderDispatcher(). .playerViewY = 180.0F;
		Minecraft.getInstance().getEntityRenderDispatcher().overrideCameraOrientation(Vector3f.YP.rotationDegrees(180));
		// Minecraft.getInstance().getEntityRenderDispatcher().render(entity, 0, 0, 0, 1, 0, matrixStack, irendertypebuffer$impl, 0);// .doRenderEntity(entity, 0.0D, 0.0D, 0.0D, 1.0F, 0.0F, false);
		matrixStack.scale(-scale, scale, scale);
		Lighting.setupForFlatItems();
		Minecraft.getInstance().getEntityRenderDispatcher().render(entity, 0, 0, 0.0D, 0.0f, 0, matrixStack, irendertypebuffer$impl, 500);
		irendertypebuffer$impl.finish();

		entity.yBodyRot = f2;
		entity.yRot = f3;
		entity.xRot = f4;
		entity.yHeadRotO = f5;
		entity.yHeadRot = f6;
		GL11.glPopMatrix();
		Lighting.turnOff();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		// GlStateManager._activeTexture(GlStateManager.lightmapTexUnit);
		GL11.glDisable(GL11.GL_TEXTURE_2D);

		// OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
		// irendertypebuffer$impl.finish();
		matrixStack.popPose();
		RenderSystem._enableTexture();
		RenderSystem._enableCull();
		// RenderSystem.bindTexture(0);
		GL11.glPopAttrib();

	}

	int							bk				= new Color(150, 150, 150).getRGB();
	public final int			BLACKLIST_VALUE	= 3;
	int							cornerBorder	= new Color(155, 155, 155).getRGB();
	public final int			DAMAGE_VALUE	= 2;
	int							darkBorder		= new Color(80, 80, 80).getRGB();
	int							lightBorder		= new Color(255, 255, 255).getRGB();
	// private static final ResourceLocation GUI_TEXTURE = new ResourceLocation("routerreborn", "textures/gui/libgui2.png");
	public final int			NBT_VALUE		= 1;

	int							newbk			= new Color(204, 204, 204).getRGB();
	private ItemGuiModuleBase	screen;

	LivingEntity				test;

	public ItemScreenBase(ItemContainerBase screenContainer, Inventory inv, Component titleIn) {
		super(screenContainer, inv, titleIn);
	}

	private void drawBk(MatrixStack matrixStack) {
		int x1, x2, y1, y2;

		x1 = (this.width - this.imageWidth);
		y1 = (this.height - this.imageHeight);
		x2 = x1 + (this.imageWidth * 2);
		y2 = y1 + (this.imageHeight * 2);

		GL11.glPushMatrix();
		GL11.glScalef(0.5f, 0.5f, 1.0f);
		fill(matrixStack, x1, y1, x2, y2, this.newbk);

		fill(matrixStack, x1, y1 - 1, x1 - 1, y2 + 1, this.lightBorder);
		fill(matrixStack, x1, y1, x2, y1 - 1, this.lightBorder);

		fill(matrixStack, x1, y2, x2, y2 + 1, this.darkBorder);
		fill(matrixStack, x2, y1 - 1, x2 + 1, y2 + 1, this.darkBorder);

		fill(matrixStack, x1, y2, x1 - 1, y2 + 1, this.cornerBorder);
		fill(matrixStack, x2, y1, x2 + 1, y1 - 1, this.cornerBorder);

		GL11.glPopMatrix();

	}

	@SuppressWarnings("deprecation")
	public void drawFilledRect(MatrixStack matrixStack, int x, int y, int width, int height, int borderColor, int fillColor) {

		final int	guiLeft	= (this.width - this.imageWidth) / 2;
		final int	guiTop	= (this.height - this.imageHeight) / 2;

		final int	x1		= (guiLeft + x) * 2;
		final int	y1		= (guiTop + y) * 2;
		final int	x2		= x1 + (width * 2);
		final int	y2		= y1 + (height * 2);

		GL11.glPushMatrix();
		GL11.glScalef(0.5f, 0.5f, 1.0f);
		fill(matrixStack, x1, y1, x2, y2, fillColor);

		fill(matrixStack, x1, y1 - 1, x1 - 1, y2 + 1, borderColor);
		fill(matrixStack, x1, y1, x2, y1 - 1, borderColor);

		fill(matrixStack, x1, y2, x2, y2 + 1, borderColor);
		fill(matrixStack, x2, y1 - 1, x2 + 1, y2 + 1, borderColor);

		// drawRect(x1, y2, x1 - 1, y2 + 1, borderColor);
		// drawRect(x2, y1, x2 + 1, y1 - 1, borderColor);

		GL11.glPopMatrix();
		GlStateManager._color4f(1, 1, 1, 1);
	}

	@SuppressWarnings("deprecation")
	@Override
	protected void renderBg(MatrixStack matrixStack, float partialTicks, int mouseX, int mouseY) {
		aTexture = Minecraft.getInstance().renderBuffers().bufferSource();

		matrixStack.pushPose();
		this.renderBackground(matrixStack);

		GlStateManager._color4f(1, 1, 1, 1);
		final int	left	= (this.width - this.imageWidth) / 2;
		final int	top		= (this.height - this.imageHeight) / 2;

		this.drawBk(matrixStack);
		for (final Slot s : this.container.slots)
			this.drawSlot(matrixStack, left, top, s.x, s.y);

		GlStateManager._color4f(1, 1, 1, 1);
		this.screen.renderBackground(matrixStack, partialTicks, mouseX, mouseY);
		// Minecraft.getInstance().getEntityRenderDispatcher().render(test, 0.0D, 0.0D, 0.0D, 0.0f, 0, matrixStack, Minecraft.getInstance().renderBuffers().bufferSource(), 500);
		matrixStack.popPose();
		drawPlayerModel(matrixStack, left + 29, top + 50, 27.5f, (float) (left + 29) - mouseX, (float) (top) - mouseY, this.test);
	}

	@Override
	protected void renderLabels(MatrixStack matrixStack, int mouseX, int mouseY) {
		// render "inventory" string manually in the correct place
		this.font.draw(matrixStack, this.inventory.getDisplayName(), 7.0f, 77f, 4210752);

		// All this does is render the text "Inventory" and the GuiName at top in the wrong place :P
		// super.renderLabels(matrixStack, mouseX, mouseY);

	}

	private void drawSlot(MatrixStack matrixStack, int left, int top, int xPos, int yPos) {
		int x1, x2, y1, y2;

		matrixStack.pushPose();
		x1 = (left + xPos) * 2;
		y1 = (top + yPos) * 2;
		x2 = x1 + 32;
		y2 = y1 + 32;

		GL11.glPushMatrix();
		GL11.glScalef(0.5f, 0.5f, 1.0f);
		fill(matrixStack, x1, y1, x2, y2, this.bk);

		fill(matrixStack, x1, y1 - 1, x1 - 1, y2 + 1, this.darkBorder);
		fill(matrixStack, x1, y1, x2, y1 - 1, this.darkBorder);

		fill(matrixStack, x1, y2, x2, y2 + 1, this.lightBorder);
		fill(matrixStack, x2, y1 - 1, x2 + 1, y2 + 1, this.lightBorder);

		fill(matrixStack, x1, y2, x1 - 1, y2 + 1, this.cornerBorder);
		fill(matrixStack, x2, y1, x2 + 1, y1 - 1, this.cornerBorder);

		GL11.glPopMatrix();
		matrixStack.popPose();
	}

	@Override
	protected void init() {
		super.init();

		final int	left	= (this.width - this.imageWidth) / 2;
		final int	top		= (this.height - this.imageHeight) / 2;

		this.screen = this.container.myItem.registerScreen();
		final Minecraft mc = Minecraft.getInstance();
		this.test = EntityType.CREEPER.create(mc.level);

		this.screen.registerButtons(this, left, top);
	}

	public FlatButton RegisterButton(FlatButton button) {
		return this.addButton(button);
	}

	@Override
	public void render(MatrixStack matrixStack, int p_render_1_, int p_render_2_, float p_render_3_) {
		super.render(matrixStack, p_render_1_, p_render_2_, p_render_3_);
		this.renderTooltip(matrixStack, p_render_1_, p_render_2_);

		// drawPlayerModel(matrixStack, p_render_1_, p_render_2_, 0, 0, 200, test);
	}

}